/* APIs missing from older Android WebViews. Loaded only in the local renderer. */
(function (root) {
    "use strict";

    var single = new Float32Array(1);
    if (!Math.fround) Math.fround = function (value) {
        single[0] = value;
        return single[0];
    };
    if (!Math.trunc) Math.trunc = function (value) {
        return value < 0 ? Math.ceil(value) : Math.floor(value);
    };
    if (!Math.sign) Math.sign = function (value) {
        return value > 0 ? 1 : (value < 0 ? -1 : +value);
    };
    if (!Math.log2) Math.log2 = function (value) { return Math.log(value) / Math.LN2; };
    if (!Math.log10) Math.log10 = function (value) { return Math.log(value) / Math.LN10; };
    if (!Math.hypot) Math.hypot = function () {
        var squared = 0;
        for (var i = 0; i < arguments.length; i++) squared += arguments[i] * arguments[i];
        return Math.sqrt(squared);
    };
    if (!Math.imul) Math.imul = function (a, b) {
        var low = (a & 65535) * (b & 65535);
        var high = (a >>> 16) * (b & 65535) + (b >>> 16) * (a & 65535);
        return (low + (high << 16)) | 0;
    };
    if (!Math.clz32) Math.clz32 = function (value) {
        value >>>= 0;
        if (!value) return 32;
        var leading = 0;
        while (!(value & 0x80000000)) {
            value <<= 1;
            leading++;
        }
        return leading;
    };
    if (!Number.isFinite) Number.isFinite = function (value) {
        return typeof value === "number" && isFinite(value);
    };
    if (!Number.isNaN) Number.isNaN = function (value) { return value !== value; };
    if (!Number.isInteger) Number.isInteger = function (value) {
        return Number.isFinite(value) && Math.floor(value) === value;
    };
    if (!Number.MAX_SAFE_INTEGER) Number.MAX_SAFE_INTEGER = 9007199254740991;
    if (!Number.EPSILON) Number.EPSILON = 2.220446049250313e-16;

    // JSBI subclasses Array and sets its prototype when native BigInt is absent.
    if (!Object.setPrototypeOf) Object.setPrototypeOf = function (object, prototype) {
        object.__proto__ = prototype;
        return object;
    };
    if (!Object.is) Object.is = function (a, b) {
        return a === b ? a !== 0 || 1 / a === 1 / b : a !== a && b !== b;
    };

    // engine.js creates the lookup tables and WebAssembly caches at startup,
    // even when Bars will use the JavaScript renderer. Only these methods are used.
    var nextTable = 0;
    function RendererTable() {
        this.slot = "__wmp8Table" + nextTable++;
        this.values = Object.create(null);
    }
    RendererTable.prototype.get = function (key) {
        return key === Object(key) ? key[this.slot] : this.values[key];
    };
    RendererTable.prototype.has = function (key) {
        return key === Object(key) ? this.slot in key : key in this.values;
    };
    RendererTable.prototype.set = function (key, value) {
        // Keep cache entries on their own buffers so discarded surfaces can be collected.
        if (key === Object(key)) Object.defineProperty(key, this.slot, { value: value, configurable: true });
        else this.values[key] = value;
        return this;
    };
    if (!root.Map) root.Map = RendererTable;
    if (!root.WeakMap) root.WeakMap = RendererTable;

    if (!Object.assign) Object.assign = function (target) {
        for (var i = 1; i < arguments.length; i++) {
            var source = arguments[i];
            if (source == null) continue;
            var keys = Object.keys(source);
            for (var k = 0; k < keys.length; k++) target[keys[k]] = source[keys[k]];
        }
        return target;
    };
    if (!Array.from) Array.from = function (source, map) {
        var output = new Array(source.length);
        for (var i = 0; i < output.length; i++) output[i] = map ? map(source[i], i) : source[i];
        return output;
    };

    function index(value, length) {
        if (value === undefined) return length;
        value = Math.trunc(value) || 0;
        return value < 0 ? Math.max(length + value, 0) : Math.min(value, length);
    }

    function fill(value, start, end) {
        var stop = index(end, this.length);
        for (var i = index(start || 0, this.length); i < stop; i++) this[i] = value;
        return this;
    }

    function copyWithin(target, start, end) {
        var to = index(target, this.length);
        var from = index(start, this.length);
        var amount = Math.min(index(end, this.length) - from, this.length - to);
        if (from < to && to < from + amount) {
            for (var i = amount - 1; i >= 0; i--) this[to + i] = this[from + i];
        } else {
            for (var j = 0; j < amount; j++) this[to + j] = this[from + j];
        }
        return this;
    }

    var arrays = [Uint8Array, Int8Array, Uint16Array, Int16Array, Uint32Array,
        Int32Array, Float32Array, Float64Array];
    if (!Array.prototype.fill) Array.prototype.fill = fill;
    for (var a = 0; a < arrays.length; a++) {
        var ctor = arrays[a];
        if (!ctor.prototype.fill) ctor.prototype.fill = fill;
        if (!ctor.prototype.copyWithin) ctor.prototype.copyWithin = copyWithin;
        if (!ctor.prototype.slice) {
            ctor.prototype.slice = (function (Type) {
                return function (from, to) { return new Type(this.subarray(from, to)); };
            }(ctor));
        }
        if (!ctor.from) {
            ctor.from = (function (Type) {
                return function (source, map) { return new Type(Array.from(source, map)); };
            }(ctor));
        }
    }

    if (!root.DataView) {
        var scratch = new ArrayBuffer(8);
        var octets = new Uint8Array(scratch);
        var nativeLittleEndian = new Uint8Array(new Uint16Array([1]).buffer)[0] === 1;
        root.DataView = function (buffer, offset, length) {
            this.bytes = length === undefined ? new Uint8Array(buffer, offset || 0)
                : new Uint8Array(buffer, offset || 0, length);
        };
        var addAccessors = function (name, Type) {
            var data = new Type(scratch, 0, 1);
            var width = Type.BYTES_PER_ELEMENT;
            root.DataView.prototype["get" + name] = function (offset, littleEndian) {
                var forward = Boolean(littleEndian) === nativeLittleEndian;
                for (var i = 0; i < width; i++) {
                    octets[i] = this.bytes[offset + (forward ? i : width - 1 - i)];
                }
                return data[0];
            };
            root.DataView.prototype["set" + name] = function (offset, value, littleEndian) {
                data[0] = value;
                var forward = Boolean(littleEndian) === nativeLittleEndian;
                for (var i = 0; i < width; i++) {
                    this.bytes[offset + (forward ? i : width - 1 - i)] = octets[i];
                }
            };
        };
        var names = ["Uint8", "Int8", "Uint16", "Int16", "Uint32", "Int32", "Float32", "Float64"];
        for (var n = 0; n < names.length; n++) addAccessors(names[n], arrays[n]);
    }
}(window));
