// Generated from wmp-legacy-visualizers cc79d5f28640d6c00926e9a90c039f645f59b03f (MIT) and JSBI (Apache-2.0).
// See tools/build-wmp8-visualizers.cjs and packaged license notices.
var Wmp8Engine = (function() {
  var __defProp = Object.defineProperty;
  var __getOwnPropDesc = Object.getOwnPropertyDescriptor;
  var __getOwnPropNames = Object.getOwnPropertyNames;
  var __hasOwnProp = Object.prototype.hasOwnProperty;
  var __esm = function(fn, res) {
    return function __init() {
      return fn && (res = (0, fn[__getOwnPropNames(fn)[0]])(fn = 0)), res;
    };
  };
  var __commonJS = function(cb, mod) {
    return function __require() {
      return mod || (0, cb[__getOwnPropNames(cb)[0]])((mod = { exports: {} }).exports, mod), mod.exports;
    };
  };
  var __export = function(target, all) {
    for (var name in all)
      __defProp(target, name, { get: all[name], enumerable: true });
  };
  var __copyProps = function(to, from, except, desc) {
    if (from && typeof from === "object" || typeof from === "function")
      for (var keys = __getOwnPropNames(from), i = 0, n = keys.length, key; i < n; i++) {
        key = keys[i];
        if (!__hasOwnProp.call(to, key) && key !== except)
          __defProp(to, key, { get: function(k) {
            return from[k];
          }.bind(null, key), enumerable: !(desc = __getOwnPropDesc(from, key)) || desc.enumerable });
      }
    return to;
  };
  var __toCommonJS = function(mod) {
    return __copyProps(__defProp({}, "__esModule", { value: true }), mod);
  };

  // node_modules/jsbi/dist/jsbi-umd.js
  var require_jsbi_umd = __commonJS({
    "node_modules/jsbi/dist/jsbi-umd.js": function(exports, module) {
      (function(e, t) {
        "object" == typeof exports && "undefined" != typeof module ? module.exports = t() : "function" == typeof define &&
        define.amd ? define(t) : (e = e || self, e.JSBI = t());
      })(exports, function() {
        "use strict";
        var e = Math.imul, t = Math.clz32;
        function i(t2, i2) {
          (null == i2 || i2 > t2.length) && (i2 = t2.length);
          for (var _2 = 0, o2 = Array(i2); _2 < i2; _2++) o2[_2] = t2[_2];
          return o2;
        }
        function _(e2) {
          if (Array.isArray(e2)) return e2;
        }
        function n(t2) {
          if (void 0 === t2) throw new ReferenceError("this hasn't been initialised - super() hasn't been called");
          return t2;
        }
        function o(i2, t2, _2) {
          return t2 = r(t2), v(i2, b() ? Reflect.construct(t2, _2 || [], r(i2).constructor) : t2.apply(i2, _2));
        }
        function l(e2, t2) {
          if (!(e2 instanceof t2)) throw new TypeError("Cannot call a class as a function");
        }
        function g(i2, t2, e2) {
          if (b()) return Reflect.construct.apply(null, arguments);
          var _2 = [null];
          _2.push.apply(_2, t2);
          var n2 = new (i2.bind.apply(i2, _2))();
          return e2 && y(n2, e2.prototype), n2;
        }
        function a(i2, e2) {
          for (var _2, n2 = 0; n2 < e2.length; n2++) _2 = e2[n2], _2.enumerable = _2.enumerable || false, _2.configurable =
          true, "value" in _2 && (_2.writable = true), Object.defineProperty(i2, D3(_2.key), _2);
        }
        function s(i2, e2, _2) {
          return e2 && a(i2.prototype, e2), _2 && a(i2, _2), Object.defineProperty(i2, "prototype", { writable: false }),
          i2;
        }
        function u2(i2, _2) {
          var e2 = "undefined" != typeof Symbol && i2[Symbol.iterator] || i2["@@iterator"];
          if (!e2) {
            if (Array.isArray(i2) || (e2 = B(i2)) || _2 && i2 && "number" == typeof i2.length) {
              e2 && (i2 = e2);
              var l2 = 0, g2 = function() {
              };
              return { s: g2, n: function() {
                return l2 >= i2.length ? { done: true } : { done: false, value: i2[l2++] };
              }, e: function(e3) {
                throw e3;
              }, f: g2 };
            }
            throw new TypeError("Invalid attempt to iterate non-iterable instance.\nIn order to be iterable, non-array ob\
jects must have a [Symbol.iterator]() method.");
          }
          var s2, d2 = true, h2 = false;
          return { s: function() {
            e2 = e2.call(i2);
          }, n: function() {
            var t2 = e2.next();
            return d2 = t2.done, t2;
          }, e: function(e3) {
            h2 = true, s2 = e3;
          }, f: function() {
            try {
              d2 || null == e2.return || e2.return();
            } finally {
              if (h2) throw s2;
            }
          } };
        }
        function r(e2) {
          return r = Object.setPrototypeOf ? Object.getPrototypeOf.bind() : function(e3) {
            return e3.__proto__ || Object.getPrototypeOf(e3);
          }, r(e2);
        }
        function d(i2, t2) {
          if ("function" != typeof t2 && null !== t2) throw new TypeError("Super expression must either be null or a fun\
ction");
          i2.prototype = Object.create(t2 && t2.prototype, { constructor: { value: i2, writable: true, configurable: true } }),
          Object.defineProperty(i2, "prototype", { writable: false }), t2 && y(i2, t2);
        }
        function h(e2) {
          try {
            return -1 !== Function.toString.call(e2).indexOf("[native code]");
          } catch (t2) {
            return "function" == typeof e2;
          }
        }
        function b() {
          try {
            var e2 = !Boolean.prototype.valueOf.call(Reflect.construct(Boolean, [], function() {
            }));
          } catch (e3) {
          }
          return (b = function() {
            return !!e2;
          })();
        }
        function m(_2, g2) {
          var l2 = null == _2 ? null : "undefined" != typeof Symbol && _2[Symbol.iterator] || _2["@@iterator"];
          if (null != l2) {
            var s2, d2, r2, h2, b2 = [], a2 = true, m2 = false;
            try {
              if (r2 = (l2 = l2.call(_2)).next, 0 === g2) {
                if (Object(l2) !== l2) return;
                a2 = false;
              } else for (; !(a2 = (s2 = r2.call(l2)).done) && (b2.push(s2.value), b2.length !== g2); a2 = true) ;
            } catch (e2) {
              m2 = true, d2 = e2;
            } finally {
              try {
                if (!a2 && null != l2.return && (h2 = l2.return(), Object(h2) !== h2)) return;
              } finally {
                if (m2) throw d2;
              }
            }
            return b2;
          }
        }
        function c() {
          throw new TypeError("Invalid attempt to destructure non-iterable instance.\nIn order to be iterable, non-array \
objects must have a [Symbol.iterator]() method.");
        }
        function v(i2, t2) {
          if (t2 && ("object" == typeof t2 || "function" == typeof t2)) return t2;
          if (void 0 !== t2) throw new TypeError("Derived constructors may only return object or undefined");
          return n(i2);
        }
        function y(i2, t2) {
          return y = Object.setPrototypeOf ? Object.setPrototypeOf.bind() : function(i3, t3) {
            return i3.__proto__ = t3, i3;
          }, y(i2, t2);
        }
        function f2(t2, i2) {
          return _(t2) || m(t2, i2) || B(t2, i2) || c();
        }
        function k(_2, t2) {
          if ("object" != typeof _2 || !_2) return _2;
          var n2 = _2[Symbol.toPrimitive];
          if (void 0 !== n2) {
            var e2 = n2.call(_2, t2 || "default");
            if ("object" != typeof e2) return e2;
            throw new TypeError("@@toPrimitive must return a primitive value.");
          }
          return ("string" === t2 ? String : Number)(_2);
        }
        function D3(e2) {
          var t2 = k(e2, "string");
          return "symbol" == typeof t2 ? t2 : t2 + "";
        }
        function p(e2) {
          "@babel/helpers - typeof";
          return p = "function" == typeof Symbol && "symbol" == typeof Symbol.iterator ? function(e3) {
            return typeof e3;
          } : function(e3) {
            return e3 && "function" == typeof Symbol && e3.constructor === Symbol && e3 !== Symbol.prototype ? "symbol" :
            typeof e3;
          }, p(e2);
        }
        function B(e2, _2) {
          if (e2) {
            if ("string" == typeof e2) return i(e2, _2);
            var n2 = {}.toString.call(e2).slice(8, -1);
            return "Object" === n2 && e2.constructor && (n2 = e2.constructor.name), "Map" === n2 || "Set" === n2 ? Array.
            from(e2) : "Arguments" === n2 || /^(?:Ui|I)nt(?:8|16|32)(?:Clamped)?Array$/.test(n2) ? i(e2, _2) : void 0;
          }
        }
        function S7(e2) {
          var i2 = "function" == typeof Map ? /* @__PURE__ */ new Map() : void 0;
          return S7 = function(e3) {
            function t2() {
              return g(e3, arguments, r(this).constructor);
            }
            if (null === e3 || !h(e3)) return e3;
            if ("function" != typeof e3) throw new TypeError("Super expression must either be null or a function");
            if (void 0 !== i2) {
              if (i2.has(e3)) return i2.get(e3);
              i2.set(e3, t2);
            }
            return t2.prototype = Object.create(e3.prototype, { constructor: { value: t2, enumerable: false, writable: true,
            configurable: true } }), y(t2, e3);
          }, S7(e2);
        }
        var C = (function(e2) {
          var t2 = Math.abs, i2 = Math.max, _2 = Math.floor;
          function g2(e3, t3) {
            var i3;
            if (l(this, g2), i3 = o(this, g2, [e3]), i3.sign = t3, Object.setPrototypeOf(i3, g2.prototype), e3 > g2.__kMaxLength)
             throw new RangeError("Maximum BigInt size exceeded");
            return i3;
          }
          return d(g2, e2), s(g2, [{ key: "toDebugString", value: function e3() {
            var t3, i3 = ["BigInt["], _3 = u2(this);
            try {
              for (_3.s(); !(t3 = _3.n()).done; ) {
                var n2 = t3.value;
                i3.push((n2 ? (n2 >>> 0).toString(16) : n2) + ", ");
              }
            } catch (e4) {
              _3.e(e4);
            } finally {
              _3.f();
            }
            return i3.push("]"), i3.join("");
          } }, { key: "toString", value: function e3() {
            var t3 = 0 < arguments.length && void 0 !== arguments[0] ? arguments[0] : 10;
            if (2 > t3 || 36 < t3) throw new RangeError("toString() radix argument must be between 2 and 36");
            return 0 === this.length ? "0" : 0 == (t3 & t3 - 1) ? g2.__toStringBasePowerOfTwo(this, t3) : g2.__toStringGeneric(
            this, t3, false);
          } }, { key: "valueOf", value: function e3() {
            throw new Error("Convert JSBI instances to native numbers using `toNumber`.");
          } }, { key: "__copy", value: function e3() {
            for (var t3 = new g2(this.length, this.sign), _3 = 0; _3 < this.length; _3++) t3[_3] = this[_3];
            return t3;
          } }, { key: "__trim", value: function e3() {
            for (var t3 = this.length, i3 = this[t3 - 1]; 0 === i3; ) t3--, i3 = this[t3 - 1], this.pop();
            return 0 === t3 && (this.sign = false), this;
          } }, { key: "__initializeDigits", value: function e3() {
            for (var t3 = 0; t3 < this.length; t3++) this[t3] = 0;
          } }, { key: "__clzmsd", value: function e3() {
            return g2.__clz30(this.__digit(this.length - 1));
          } }, { key: "__inplaceMultiplyAdd", value: function n2(e3, t3, _3) {
            _3 > this.length && (_3 = this.length);
            for (var o2 = 32767 & e3, l2 = e3 >>> 15, a2 = 0, s2 = t3, u3 = 0; u3 < _3; u3++) {
              var r2 = this.__digit(u3), h2 = 32767 & r2, b2 = r2 >>> 15, m2 = g2.__imul(h2, o2), c2 = g2.__imul(h2, l2),
              v2 = g2.__imul(b2, o2), y2 = g2.__imul(b2, l2), f3 = s2 + m2 + a2;
              a2 = f3 >>> 30, f3 &= 1073741823, f3 += ((32767 & c2) << 15) + ((32767 & v2) << 15), a2 += f3 >>> 30, s2 =
              y2 + (c2 >>> 15) + (v2 >>> 15), this.__setDigit(u3, 1073741823 & f3);
            }
            if (0 !== a2 || 0 !== s2) throw new Error("implementation bug");
          } }, { key: "__inplaceAdd", value: function n2(e3, t3, _3) {
            for (var o2, l2 = 0, g3 = 0; g3 < _3; g3++) o2 = this.__halfDigit(t3 + g3) + e3.__halfDigit(g3) + l2, l2 = o2 >>>
            15, this.__setHalfDigit(t3 + g3, 32767 & o2);
            return l2;
          } }, { key: "__inplaceSub", value: function n2(e3, t3, _3) {
            var o2 = _3 - 1 >>> 1, l2 = 0;
            if (1 & t3) {
              t3 >>= 1;
              for (var g3 = this.__digit(t3), a2 = 32767 & g3, s2 = 0; s2 < o2; s2++) {
                var u3 = e3.__digit(s2), r2 = (g3 >>> 15) - (32767 & u3) - l2;
                l2 = 1 & r2 >>> 15, this.__setDigit(t3 + s2, (32767 & r2) << 15 | 32767 & a2), g3 = this.__digit(t3 + s2 +
                1), a2 = (32767 & g3) - (u3 >>> 15) - l2, l2 = 1 & a2 >>> 15;
              }
              var d2 = e3.__digit(s2), h2 = (g3 >>> 15) - (32767 & d2) - l2;
              l2 = 1 & h2 >>> 15, this.__setDigit(t3 + s2, (32767 & h2) << 15 | 32767 & a2);
              var b2 = d2 >>> 15;
              if (t3 + s2 + 1 >= this.length) throw new RangeError("out of bounds");
              0 == (1 & _3) && (g3 = this.__digit(t3 + s2 + 1), a2 = (32767 & g3) - b2 - l2, l2 = 1 & a2 >>> 15, this.__setDigit(
              t3 + e3.length, 1073709056 & g3 | 32767 & a2));
            } else {
              t3 >>= 1;
              for (var m2 = 0; m2 < e3.length - 1; m2++) {
                var c2 = this.__digit(t3 + m2), v2 = e3.__digit(m2), y2 = (32767 & c2) - (32767 & v2) - l2;
                l2 = 1 & y2 >>> 15;
                var f3 = (c2 >>> 15) - (v2 >>> 15) - l2;
                l2 = 1 & f3 >>> 15, this.__setDigit(t3 + m2, (32767 & f3) << 15 | 32767 & y2);
              }
              var k2 = this.__digit(t3 + m2), D4 = e3.__digit(m2), p2 = (32767 & k2) - (32767 & D4) - l2;
              l2 = 1 & p2 >>> 15;
              var B2 = 0;
              0 == (1 & _3) && (B2 = (k2 >>> 15) - (D4 >>> 15) - l2, l2 = 1 & B2 >>> 15), this.__setDigit(t3 + m2, (32767 &
              B2) << 15 | 32767 & p2);
            }
            return l2;
          } }, { key: "__inplaceRightShift", value: function t3(e3) {
            if (0 !== e3) {
              for (var _3, n2 = this.__digit(0) >>> e3, o2 = this.length - 1, l2 = 0; l2 < o2; l2++) _3 = this.__digit(l2 +
              1), this.__setDigit(l2, 1073741823 & _3 << 30 - e3 | n2), n2 = _3 >>> e3;
              this.__setDigit(o2, n2);
            }
          } }, { key: "__digit", value: function t3(e3) {
            return this[e3];
          } }, { key: "__unsignedDigit", value: function t3(e3) {
            return this[e3] >>> 0;
          } }, { key: "__setDigit", value: function i3(e3, t3) {
            this[e3] = 0 | t3;
          } }, { key: "__setDigitGrow", value: function i3(e3, t3) {
            this[e3] = 0 | t3;
          } }, { key: "__halfDigitLength", value: function e3() {
            var t3 = this.length;
            return 32767 >= this.__unsignedDigit(t3 - 1) ? 2 * t3 - 1 : 2 * t3;
          } }, { key: "__halfDigit", value: function t3(e3) {
            return 32767 & this[e3 >>> 1] >>> 15 * (1 & e3);
          } }, { key: "__setHalfDigit", value: function i3(e3, t3) {
            var _3 = e3 >>> 1, n2 = this.__digit(_3), o2 = 1 & e3 ? 32767 & n2 | t3 << 15 : 1073709056 & n2 | 32767 & t3;
            this.__setDigit(_3, o2);
          } }], [{ key: "BigInt", value: function t3(e3) {
            var i3 = Number.isFinite;
            if ("number" == typeof e3) {
              if (0 === e3) return g2.__zero();
              if (g2.__isOneDigitInt(e3)) return 0 > e3 ? g2.__oneDigit(-e3, true) : g2.__oneDigit(e3, false);
              if (!i3(e3) || _2(e3) !== e3) throw new RangeError("The number " + e3 + " cannot be converted to BigInt be\
cause it is not an integer");
              return g2.__fromDouble(e3);
            }
            if ("string" == typeof e3) {
              var n2 = g2.__fromString(e3);
              if (null === n2) throw new SyntaxError("Cannot convert " + e3 + " to a BigInt");
              return n2;
            }
            if ("boolean" == typeof e3) return true === e3 ? g2.__oneDigit(1, false) : g2.__zero();
            if ("object" === p(e3)) {
              if (e3.constructor === g2) return e3;
              var o2 = g2.__toPrimitive(e3);
              return g2.BigInt(o2);
            }
            throw new TypeError("Cannot convert " + e3 + " to a BigInt");
          } }, { key: "toNumber", value: function t3(e3) {
            var i3 = e3.length;
            if (0 === i3) return 0;
            if (1 === i3) {
              var _3 = e3.__unsignedDigit(0);
              return e3.sign ? -_3 : _3;
            }
            var n2 = e3.__digit(i3 - 1), o2 = g2.__clz30(n2), l2 = 30 * i3 - o2;
            if (1024 < l2) return e3.sign ? -Infinity : 1 / 0;
            var a2 = l2 - 1, s2 = n2, u3 = i3 - 1, r2 = o2 + 3, d2 = 32 === r2 ? 0 : s2 << r2;
            d2 >>>= 12;
            var h2 = r2 - 12, b2 = 12 <= r2 ? 0 : s2 << 20 + r2, m2 = 20 + r2;
            for (0 < h2 && 0 < u3 && (u3--, s2 = e3.__digit(u3), d2 |= s2 >>> 30 - h2, b2 = s2 << h2 + 2, m2 = h2 + 2); 0 <
            m2 && 0 < u3; ) u3--, s2 = e3.__digit(u3), b2 |= 30 <= m2 ? s2 << m2 - 30 : s2 >>> 30 - m2, m2 -= 30;
            var c2 = g2.__decideRounding(e3, m2, u3, s2);
            if ((1 === c2 || 0 === c2 && 1 == (1 & b2)) && (b2 = b2 + 1 >>> 0, 0 === b2 && (d2++, 0 != d2 >>> 20 && (d2 =
            0, a2++, 1023 < a2)))) return e3.sign ? -Infinity : 1 / 0;
            var v2 = e3.sign ? -2147483648 : 0;
            return a2 = a2 + 1023 << 20, g2.__kBitConversionInts[g2.__kBitConversionIntHigh] = v2 | a2 | d2, g2.__kBitConversionInts[g2.
            __kBitConversionIntLow] = b2, g2.__kBitConversionDouble[0];
          } }, { key: "unaryMinus", value: function t3(e3) {
            if (0 === e3.length) return e3;
            var i3 = e3.__copy();
            return i3.sign = !e3.sign, i3;
          } }, { key: "bitwiseNot", value: function t3(e3) {
            return e3.sign ? g2.__absoluteSubOne(e3).__trim() : g2.__absoluteAddOne(e3, true);
          } }, { key: "exponentiate", value: function i3(e3, t3) {
            if (t3.sign) throw new RangeError("Exponent must be positive");
            if (0 === t3.length) return g2.__oneDigit(1, false);
            if (0 === e3.length) return e3;
            if (1 === e3.length && 1 === e3.__digit(0)) return e3.sign && 0 == (1 & t3.__digit(0)) ? g2.unaryMinus(e3) :
            e3;
            if (1 < t3.length) throw new RangeError("BigInt too big");
            var _3 = t3.__unsignedDigit(0);
            if (1 === _3) return e3;
            if (_3 >= g2.__kMaxLengthBits) throw new RangeError("BigInt too big");
            if (1 === e3.length && 2 === e3.__digit(0)) {
              var n2 = 1 + (0 | _3 / 30), o2 = e3.sign && 0 != (1 & _3), l2 = new g2(n2, o2);
              l2.__initializeDigits();
              var a2 = 1 << _3 % 30;
              return l2.__setDigit(n2 - 1, a2), l2;
            }
            var s2 = null, u3 = e3;
            for (0 != (1 & _3) && (s2 = e3), _3 >>= 1; 0 !== _3; _3 >>= 1) u3 = g2.multiply(u3, u3), 0 != (1 & _3) && (null ===
            s2 ? s2 = u3 : s2 = g2.multiply(s2, u3));
            return s2;
          } }, { key: "multiply", value: function _3(e3, t3) {
            if (0 === e3.length) return e3;
            if (0 === t3.length) return t3;
            var n2 = e3.length + t3.length;
            30 <= e3.__clzmsd() + t3.__clzmsd() && n2--;
            var o2 = new g2(n2, e3.sign !== t3.sign);
            o2.__initializeDigits();
            for (var l2 = 0; l2 < e3.length; l2++) g2.__multiplyAccumulate(t3, e3.__digit(l2), o2, l2);
            return o2.__trim();
          } }, { key: "divide", value: function i3(e3, t3) {
            if (0 === t3.length) throw new RangeError("Division by zero");
            if (0 > g2.__absoluteCompare(e3, t3)) return g2.__zero();
            var _3, n2 = e3.sign !== t3.sign, o2 = t3.__unsignedDigit(0);
            if (1 === t3.length && 32767 >= o2) {
              if (1 === o2) return n2 === e3.sign ? e3 : g2.unaryMinus(e3);
              _3 = g2.__absoluteDivSmall(e3, o2, null);
            } else _3 = g2.__absoluteDivLarge(e3, t3, true, false);
            return _3.sign = n2, _3.__trim();
          } }, { key: "remainder", value: function i3(e3, t3) {
            if (0 === t3.length) throw new RangeError("Division by zero");
            if (0 > g2.__absoluteCompare(e3, t3)) return e3;
            var _3 = t3.__unsignedDigit(0);
            if (1 === t3.length && 32767 >= _3) {
              if (1 === _3) return g2.__zero();
              var n2 = g2.__absoluteModSmall(e3, _3);
              return 0 === n2 ? g2.__zero() : g2.__oneDigit(n2, e3.sign);
            }
            var i4 = g2.__absoluteDivLarge(e3, t3, false, true);
            return i4.sign = e3.sign, i4.__trim();
          } }, { key: "add", value: function i3(e3, t3) {
            var _3 = e3.sign;
            return _3 === t3.sign ? g2.__absoluteAdd(e3, t3, _3) : 0 <= g2.__absoluteCompare(e3, t3) ? g2.__absoluteSub(
            e3, t3, _3) : g2.__absoluteSub(t3, e3, !_3);
          } }, { key: "subtract", value: function i3(e3, t3) {
            var _3 = e3.sign;
            return _3 === t3.sign ? 0 <= g2.__absoluteCompare(e3, t3) ? g2.__absoluteSub(e3, t3, _3) : g2.__absoluteSub(
            t3, e3, !_3) : g2.__absoluteAdd(e3, t3, _3);
          } }, { key: "leftShift", value: function i3(e3, t3) {
            return 0 === t3.length || 0 === e3.length ? e3 : t3.sign ? g2.__rightShiftByAbsolute(e3, t3) : g2.__leftShiftByAbsolute(
            e3, t3);
          } }, { key: "signedRightShift", value: function i3(e3, t3) {
            return 0 === t3.length || 0 === e3.length ? e3 : t3.sign ? g2.__leftShiftByAbsolute(e3, t3) : g2.__rightShiftByAbsolute(
            e3, t3);
          } }, { key: "unsignedRightShift", value: function e3() {
            throw new TypeError("BigInts have no unsigned right shift; use >> instead");
          } }, { key: "lessThan", value: function i3(e3, t3) {
            return 0 > g2.__compareToBigInt(e3, t3);
          } }, { key: "lessThanOrEqual", value: function i3(e3, t3) {
            return 0 >= g2.__compareToBigInt(e3, t3);
          } }, { key: "greaterThan", value: function i3(e3, t3) {
            return 0 < g2.__compareToBigInt(e3, t3);
          } }, { key: "greaterThanOrEqual", value: function i3(e3, t3) {
            return 0 <= g2.__compareToBigInt(e3, t3);
          } }, { key: "equal", value: function _3(e3, t3) {
            if (e3.sign !== t3.sign) return false;
            if (e3.length !== t3.length) return false;
            for (var n2 = 0; n2 < e3.length; n2++) if (e3.__digit(n2) !== t3.__digit(n2)) return false;
            return true;
          } }, { key: "notEqual", value: function i3(e3, t3) {
            return !g2.equal(e3, t3);
          } }, { key: "bitwiseAnd", value: function _3(e3, t3) {
            if (!e3.sign && !t3.sign) return g2.__absoluteAnd(e3, t3).__trim();
            if (e3.sign && t3.sign) {
              var n2 = i2(e3.length, t3.length) + 1, o2 = g2.__absoluteSubOne(e3, n2), l2 = g2.__absoluteSubOne(t3);
              return o2 = g2.__absoluteOr(o2, l2, o2), g2.__absoluteAddOne(o2, true, o2).__trim();
            }
            if (e3.sign) {
              var a2 = [t3, e3];
              e3 = a2[0], t3 = a2[1];
            }
            return g2.__absoluteAndNot(e3, g2.__absoluteSubOne(t3)).__trim();
          } }, { key: "bitwiseXor", value: function _3(e3, t3) {
            if (!e3.sign && !t3.sign) return g2.__absoluteXor(e3, t3).__trim();
            if (e3.sign && t3.sign) {
              var n2 = i2(e3.length, t3.length), o2 = g2.__absoluteSubOne(e3, n2), l2 = g2.__absoluteSubOne(t3);
              return g2.__absoluteXor(o2, l2, o2).__trim();
            }
            var a2 = i2(e3.length, t3.length) + 1;
            if (e3.sign) {
              var s2 = [t3, e3];
              e3 = s2[0], t3 = s2[1];
            }
            var u3 = g2.__absoluteSubOne(t3, a2);
            return u3 = g2.__absoluteXor(u3, e3, u3), g2.__absoluteAddOne(u3, true, u3).__trim();
          } }, { key: "bitwiseOr", value: function _3(e3, t3) {
            var n2 = i2(e3.length, t3.length);
            if (!e3.sign && !t3.sign) return g2.__absoluteOr(e3, t3).__trim();
            if (e3.sign && t3.sign) {
              var o2 = g2.__absoluteSubOne(e3, n2), l2 = g2.__absoluteSubOne(t3);
              return o2 = g2.__absoluteAnd(o2, l2, o2), g2.__absoluteAddOne(o2, true, o2).__trim();
            }
            if (e3.sign) {
              var a2 = [t3, e3];
              e3 = a2[0], t3 = a2[1];
            }
            var s2 = g2.__absoluteSubOne(t3, n2);
            return s2 = g2.__absoluteAndNot(s2, e3, s2), g2.__absoluteAddOne(s2, true, s2).__trim();
          } }, { key: "asIntN", value: function o2(e3, t3) {
            if (0 === t3.length) return t3;
            if (e3 = _2(e3), 0 > e3) throw new RangeError("Invalid value: not (convertible to) a safe integer");
            if (0 === e3) return g2.__zero();
            if (e3 >= g2.__kMaxLengthBits) return t3;
            var l2 = 0 | (e3 + 29) / 30;
            if (t3.length < l2) return t3;
            var a2 = t3.__unsignedDigit(l2 - 1), s2 = 1 << (e3 - 1) % 30;
            if (t3.length === l2 && a2 < s2) return t3;
            var u3 = (a2 & s2) === s2;
            if (!u3) return g2.__truncateToNBits(e3, t3);
            if (!t3.sign) return g2.__truncateAndSubFromPowerOfTwo(e3, t3, true);
            if (0 == (a2 & s2 - 1)) {
              for (var r2 = l2 - 2; 0 <= r2; r2--) if (0 !== t3.__digit(r2)) return g2.__truncateAndSubFromPowerOfTwo(e3,
              t3, false);
              return t3.length === l2 && a2 === s2 ? t3 : g2.__truncateToNBits(e3, t3);
            }
            return g2.__truncateAndSubFromPowerOfTwo(e3, t3, false);
          } }, { key: "asUintN", value: function i3(e3, t3) {
            if (0 === t3.length) return t3;
            if (e3 = _2(e3), 0 > e3) throw new RangeError("Invalid value: not (convertible to) a safe integer");
            if (0 === e3) return g2.__zero();
            if (t3.sign) {
              if (e3 > g2.__kMaxLengthBits) throw new RangeError("BigInt too big");
              return g2.__truncateAndSubFromPowerOfTwo(e3, t3, false);
            }
            if (e3 >= g2.__kMaxLengthBits) return t3;
            var o2 = 0 | (e3 + 29) / 30;
            if (t3.length < o2) return t3;
            var l2 = e3 % 30;
            if (t3.length == o2) {
              if (0 === l2) return t3;
              var a2 = t3.__digit(o2 - 1);
              if (0 == a2 >>> l2) return t3;
            }
            return g2.__truncateToNBits(e3, t3);
          } }, { key: "ADD", value: function i3(e3, t3) {
            if (e3 = g2.__toPrimitive(e3), t3 = g2.__toPrimitive(t3), "string" == typeof e3) return "string" != typeof t3 &&
            (t3 = t3.toString()), e3 + t3;
            if ("string" == typeof t3) return e3.toString() + t3;
            if (e3 = g2.__toNumeric(e3), t3 = g2.__toNumeric(t3), g2.__isBigInt(e3) && g2.__isBigInt(t3)) return g2.add(
            e3, t3);
            if ("number" == typeof e3 && "number" == typeof t3) return e3 + t3;
            throw new TypeError("Cannot mix BigInt and other types, use explicit conversions");
          } }, { key: "LT", value: function i3(e3, t3) {
            return g2.__compare(e3, t3, 0);
          } }, { key: "LE", value: function i3(e3, t3) {
            return g2.__compare(e3, t3, 1);
          } }, { key: "GT", value: function i3(e3, t3) {
            return g2.__compare(e3, t3, 2);
          } }, { key: "GE", value: function i3(e3, t3) {
            return g2.__compare(e3, t3, 3);
          } }, { key: "EQ", value: function i3(e3, t3) {
            for (; true; ) {
              if (g2.__isBigInt(e3)) return g2.__isBigInt(t3) ? g2.equal(e3, t3) : g2.EQ(t3, e3);
              if ("number" == typeof e3) {
                if (g2.__isBigInt(t3)) return g2.__equalToNumber(t3, e3);
                if ("object" !== p(t3)) return e3 == t3;
                t3 = g2.__toPrimitive(t3);
              } else if ("string" == typeof e3) {
                if (g2.__isBigInt(t3)) return e3 = g2.__fromString(e3), null !== e3 && g2.equal(e3, t3);
                if ("object" !== p(t3)) return e3 == t3;
                t3 = g2.__toPrimitive(t3);
              } else if ("boolean" == typeof e3) {
                if (g2.__isBigInt(t3)) return g2.__equalToNumber(t3, +e3);
                if ("object" !== p(t3)) return e3 == t3;
                t3 = g2.__toPrimitive(t3);
              } else if ("symbol" === p(e3)) {
                if (g2.__isBigInt(t3)) return false;
                if ("object" !== p(t3)) return e3 == t3;
                t3 = g2.__toPrimitive(t3);
              } else if ("object" === p(e3)) {
                if ("object" === p(t3) && t3.constructor !== g2) return e3 == t3;
                e3 = g2.__toPrimitive(e3);
              } else return e3 == t3;
            }
          } }, { key: "NE", value: function i3(e3, t3) {
            return !g2.EQ(e3, t3);
          } }, { key: "DataViewGetBigInt64", value: function i3(e3, t3) {
            var _3 = !!(2 < arguments.length && void 0 !== arguments[2]) && arguments[2];
            return g2.asIntN(64, g2.DataViewGetBigUint64(e3, t3, _3));
          } }, { key: "DataViewGetBigUint64", value: function i3(e3, t3) {
            var _3 = !!(2 < arguments.length && void 0 !== arguments[2]) && arguments[2], n2 = _3 ? [4, 0] : [0, 4], o2 = f2(
            n2, 2), a2 = o2[0], s2 = o2[1], l2 = e3.getUint32(t3 + a2, _3), u3 = e3.getUint32(t3 + s2, _3), r2 = new g2(
            3, false);
            return r2.__setDigit(0, 1073741823 & u3), r2.__setDigit(1, (268435455 & l2) << 2 | u3 >>> 30), r2.__setDigit(
            2, l2 >>> 28), r2.__trim();
          } }, { key: "DataViewSetBigInt64", value: function _3(e3, t3, i3) {
            var n2 = !!(3 < arguments.length && void 0 !== arguments[3]) && arguments[3];
            g2.DataViewSetBigUint64(e3, t3, i3, n2);
          } }, { key: "DataViewSetBigUint64", value: function _3(e3, t3, i3) {
            var n2 = !!(3 < arguments.length && void 0 !== arguments[3]) && arguments[3];
            i3 = g2.asUintN(64, i3);
            var o2 = 0, a2 = 0;
            if (0 < i3.length && (a2 = i3.__digit(0), 1 < i3.length)) {
              var s2 = i3.__digit(1);
              a2 |= s2 << 30, o2 = s2 >>> 2, 2 < i3.length && (o2 |= i3.__digit(2) << 28);
            }
            var u3 = n2 ? [4, 0] : [0, 4], r2 = f2(u3, 2), d2 = r2[0], h2 = r2[1];
            e3.setUint32(t3 + d2, o2, n2), e3.setUint32(t3 + h2, a2, n2);
          } }, { key: "__zero", value: function e3() {
            return new g2(0, false);
          } }, { key: "__oneDigit", value: function i3(e3, t3) {
            var _3 = new g2(1, t3);
            return _3.__setDigit(0, e3), _3;
          } }, { key: "__decideRounding", value: function n2(e3, t3, i3, _3) {
            if (0 < t3) return -1;
            var o2;
            if (0 > t3) o2 = -t3 - 1;
            else {
              if (0 === i3) return -1;
              i3--, _3 = e3.__digit(i3), o2 = 29;
            }
            var l2 = 1 << o2;
            if (0 == (_3 & l2)) return -1;
            if (l2 -= 1, 0 != (_3 & l2)) return 1;
            for (; 0 < i3; ) if (i3--, 0 !== e3.__digit(i3)) return 1;
            return 0;
          } }, { key: "__fromDouble", value: function t3(e3) {
            var i3 = 0 > e3;
            g2.__kBitConversionDouble[0] = e3;
            var _3, n2 = 2047 & g2.__kBitConversionInts[g2.__kBitConversionIntHigh] >>> 20, o2 = n2 - 1023, l2 = (0 | o2 /
            30) + 1, a2 = new g2(l2, i3), s2 = 1048576, u3 = 1048575 & g2.__kBitConversionInts[g2.__kBitConversionIntHigh] |
            s2, r2 = g2.__kBitConversionInts[g2.__kBitConversionIntLow], d2 = 20, h2 = o2 % 30, b2 = 0;
            if (h2 < d2) {
              var m2 = d2 - h2;
              b2 = m2 + 32, _3 = u3 >>> m2, u3 = u3 << 32 - m2 | r2 >>> m2, r2 <<= 32 - m2;
            } else if (h2 === d2) b2 = 32, _3 = u3, u3 = r2, r2 = 0;
            else {
              var c2 = h2 - d2;
              b2 = 32 - c2, _3 = u3 << c2 | r2 >>> 32 - c2, u3 = r2 << c2, r2 = 0;
            }
            a2.__setDigit(l2 - 1, _3);
            for (var v2 = l2 - 2; 0 <= v2; v2--) 0 < b2 ? (b2 -= 30, _3 = u3 >>> 2, u3 = u3 << 30 | r2 >>> 2, r2 <<= 30) :
            _3 = 0, a2.__setDigit(v2, _3);
            return a2.__trim();
          } }, { key: "__isWhitespace", value: function t3(e3) {
            return !!(13 >= e3 && 9 <= e3) || (159 >= e3 ? 32 == e3 : 131071 >= e3 ? 160 == e3 || 5760 == e3 : 196607 >=
            e3 ? (e3 &= 131071, 10 >= e3 || 40 == e3 || 41 == e3 || 47 == e3 || 95 == e3 || 4096 == e3) : 65279 == e3);
          } }, { key: "__fromString", value: function t3(e3) {
            var i3 = 1 < arguments.length && void 0 !== arguments[1] ? arguments[1] : 0, _3 = 0, n2 = e3.length, o2 = 0;
            if (o2 === n2) return g2.__zero();
            for (var l2 = e3.charCodeAt(o2); g2.__isWhitespace(l2); ) {
              if (++o2 === n2) return g2.__zero();
              l2 = e3.charCodeAt(o2);
            }
            if (43 === l2) {
              if (++o2 === n2) return null;
              l2 = e3.charCodeAt(o2), _3 = 1;
            } else if (45 === l2) {
              if (++o2 === n2) return null;
              l2 = e3.charCodeAt(o2), _3 = -1;
            }
            if (0 === i3) {
              if (i3 = 10, 48 === l2) {
                if (++o2 === n2) return g2.__zero();
                if (l2 = e3.charCodeAt(o2), 88 === l2 || 120 === l2) {
                  if (i3 = 16, ++o2 === n2) return null;
                  l2 = e3.charCodeAt(o2);
                } else if (79 === l2 || 111 === l2) {
                  if (i3 = 8, ++o2 === n2) return null;
                  l2 = e3.charCodeAt(o2);
                } else if (66 === l2 || 98 === l2) {
                  if (i3 = 2, ++o2 === n2) return null;
                  l2 = e3.charCodeAt(o2);
                }
              }
            } else if (16 === i3 && 48 === l2) {
              if (++o2 === n2) return g2.__zero();
              if (l2 = e3.charCodeAt(o2), 88 === l2 || 120 === l2) {
                if (++o2 === n2) return null;
                l2 = e3.charCodeAt(o2);
              }
            }
            if (0 !== _3 && 10 !== i3) return null;
            for (; 48 === l2; ) {
              if (++o2 === n2) return g2.__zero();
              l2 = e3.charCodeAt(o2);
            }
            var a2 = n2 - o2, s2 = g2.__kMaxBitsPerChar[i3], u3 = g2.__kBitsPerCharTableMultiplier - 1;
            if (a2 > 1073741824 / s2) return null;
            var r2 = s2 * a2 + u3 >>> g2.__kBitsPerCharTableShift, h2 = 0 | (r2 + 29) / 30, b2 = new g2(h2, false), c2 = 10 >
            i3 ? i3 : 10, v2 = 10 < i3 ? i3 - 10 : 0;
            if (0 == (i3 & i3 - 1)) {
              s2 >>= g2.__kBitsPerCharTableShift;
              var y2 = [], f3 = [], k2 = false;
              do {
                for (var D4, p2 = 0, B2 = 0; true; ) {
                  if (D4 = void 0, l2 - 48 >>> 0 < c2) D4 = l2 - 48;
                  else if ((32 | l2) - 97 >>> 0 < v2) D4 = (32 | l2) - 87;
                  else {
                    k2 = true;
                    break;
                  }
                  if (B2 += s2, p2 = p2 << s2 | D4, ++o2 === n2) {
                    k2 = true;
                    break;
                  }
                  if (l2 = e3.charCodeAt(o2), 30 < B2 + s2) break;
                }
                y2.push(p2), f3.push(B2);
              } while (!k2);
              g2.__fillFromParts(b2, y2, f3);
            } else {
              b2.__initializeDigits();
              var S8 = false, C7 = 0;
              do {
                for (var I, A2 = 0, T3 = 1; true; ) {
                  if (I = void 0, l2 - 48 >>> 0 < c2) I = l2 - 48;
                  else if ((32 | l2) - 97 >>> 0 < v2) I = (32 | l2) - 87;
                  else {
                    S8 = true;
                    break;
                  }
                  var P3 = T3 * i3;
                  if (1073741823 < P3) break;
                  if (T3 = P3, A2 = A2 * i3 + I, C7++, ++o2 === n2) {
                    S8 = true;
                    break;
                  }
                  l2 = e3.charCodeAt(o2);
                }
                u3 = 30 * g2.__kBitsPerCharTableMultiplier - 1;
                var O = 0 | (s2 * C7 + u3 >>> g2.__kBitsPerCharTableShift) / 30;
                b2.__inplaceMultiplyAdd(T3, A2, O);
              } while (!S8);
            }
            if (o2 !== n2) {
              if (!g2.__isWhitespace(l2)) return null;
              for (o2++; o2 < n2; o2++) if (l2 = e3.charCodeAt(o2), !g2.__isWhitespace(l2)) return null;
            }
            return b2.sign = -1 === _3, b2.__trim();
          } }, { key: "__fillFromParts", value: function n2(e3, t3, _3) {
            for (var o2 = 0, l2 = 0, g3 = 0, a2 = t3.length - 1; 0 <= a2; a2--) {
              var s2 = t3[a2], u3 = _3[a2];
              l2 |= s2 << g3, g3 += u3, 30 === g3 ? (e3.__setDigit(o2++, l2), g3 = 0, l2 = 0) : 30 < g3 && (e3.__setDigit(
              o2++, 1073741823 & l2), g3 -= 30, l2 = s2 >>> u3 - g3);
            }
            if (0 !== l2) {
              if (o2 >= e3.length) throw new Error("implementation bug");
              e3.__setDigit(o2++, l2);
            }
            for (; o2 < e3.length; o2++) e3.__setDigit(o2, 0);
          } }, { key: "__toStringBasePowerOfTwo", value: function _3(e3, t3) {
            var n2 = e3.length, o2 = t3 - 1;
            o2 = (85 & o2 >>> 1) + (85 & o2), o2 = (51 & o2 >>> 2) + (51 & o2), o2 = (15 & o2 >>> 4) + (15 & o2);
            var l2 = o2, a2 = t3 - 1, s2 = e3.__digit(n2 - 1), u3 = g2.__clz30(s2), r2 = 30 * n2 - u3, d2 = 0 | (r2 + l2 -
            1) / l2;
            if (e3.sign && d2++, 268435456 < d2) throw new Error("string too long");
            for (var h2 = Array(d2), b2 = d2 - 1, m2 = 0, c2 = 0, v2 = 0; v2 < n2 - 1; v2++) {
              var y2 = e3.__digit(v2), f3 = (m2 | y2 << c2) & a2;
              h2[b2--] = g2.__kConversionChars[f3];
              var k2 = l2 - c2;
              for (m2 = y2 >>> k2, c2 = 30 - k2; c2 >= l2; ) h2[b2--] = g2.__kConversionChars[m2 & a2], m2 >>>= l2, c2 -=
              l2;
            }
            var D4 = (m2 | s2 << c2) & a2;
            for (h2[b2--] = g2.__kConversionChars[D4], m2 = s2 >>> l2 - c2; 0 !== m2; ) h2[b2--] = g2.__kConversionChars[m2 &
            a2], m2 >>>= l2;
            if (e3.sign && (h2[b2--] = "-"), -1 !== b2) throw new Error("implementation bug");
            return h2.join("");
          } }, { key: "__toStringGeneric", value: function n2(e3, t3, _3) {
            var o2 = e3.length;
            if (0 === o2) return "";
            if (1 === o2) {
              var l2 = e3.__unsignedDigit(0).toString(t3);
              return false === _3 && e3.sign && (l2 = "-" + l2), l2;
            }
            var a2 = 30 * o2 - g2.__clz30(e3.__digit(o2 - 1)), s2 = g2.__kMaxBitsPerChar[t3], u3 = s2 - 1, r2 = a2 * g2.
            __kBitsPerCharTableMultiplier;
            r2 += u3 - 1, r2 = 0 | r2 / u3;
            var d2, h2, b2 = r2 + 1 >> 1, m2 = g2.exponentiate(g2.__oneDigit(t3, false), g2.__oneDigit(b2, false)), c2 = m2.
            __unsignedDigit(0);
            if (1 === m2.length && 32767 >= c2) {
              d2 = new g2(e3.length, false), d2.__initializeDigits();
              for (var v2, y2 = 0, f3 = 2 * e3.length - 1; 0 <= f3; f3--) v2 = y2 << 15 | e3.__halfDigit(f3), d2.__setHalfDigit(
              f3, 0 | v2 / c2), y2 = 0 | v2 % c2;
              h2 = y2.toString(t3);
            } else {
              var k2 = g2.__absoluteDivLarge(e3, m2, true, true);
              d2 = k2.quotient;
              var D4 = k2.remainder.__trim();
              h2 = g2.__toStringGeneric(D4, t3, true);
            }
            d2.__trim();
            for (var p2 = g2.__toStringGeneric(d2, t3, true); h2.length < b2; ) h2 = "0" + h2;
            return false === _3 && e3.sign && (p2 = "-" + p2), p2 + h2;
          } }, { key: "__unequalSign", value: function t3(e3) {
            return e3 ? -1 : 1;
          } }, { key: "__absoluteGreater", value: function t3(e3) {
            return e3 ? -1 : 1;
          } }, { key: "__absoluteLess", value: function t3(e3) {
            return e3 ? 1 : -1;
          } }, { key: "__compareToBigInt", value: function i3(e3, t3) {
            var _3 = e3.sign;
            if (_3 !== t3.sign) return g2.__unequalSign(_3);
            var n2 = g2.__absoluteCompare(e3, t3);
            return 0 < n2 ? g2.__absoluteGreater(_3) : 0 > n2 ? g2.__absoluteLess(_3) : 0;
          } }, { key: "__compareToNumber", value: function _3(e3, i3) {
            if (g2.__isOneDigitInt(i3)) {
              var n2 = e3.sign, o2 = 0 > i3;
              if (n2 !== o2) return g2.__unequalSign(n2);
              if (0 === e3.length) {
                if (o2) throw new Error("implementation bug");
                return 0 === i3 ? 0 : -1;
              }
              if (1 < e3.length) return g2.__absoluteGreater(n2);
              var l2 = t2(i3), a2 = e3.__unsignedDigit(0);
              return a2 > l2 ? g2.__absoluteGreater(n2) : a2 < l2 ? g2.__absoluteLess(n2) : 0;
            }
            return g2.__compareToDouble(e3, i3);
          } }, { key: "__compareToDouble", value: function i3(e3, t3) {
            if (t3 !== t3) return t3;
            if (t3 === 1 / 0) return -1;
            if (t3 === -Infinity) return 1;
            var _3 = e3.sign, n2 = 0 > t3;
            if (_3 !== n2) return g2.__unequalSign(_3);
            if (0 === t3) throw new Error("implementation bug: should be handled elsewhere");
            if (0 === e3.length) return -1;
            g2.__kBitConversionDouble[0] = t3;
            var o2 = 2047 & g2.__kBitConversionInts[g2.__kBitConversionIntHigh] >>> 20;
            if (2047 == o2) throw new Error("implementation bug: handled elsewhere");
            var l2 = o2 - 1023;
            if (0 > l2) return g2.__absoluteGreater(_3);
            var a2 = e3.length, s2 = e3.__digit(a2 - 1), u3 = g2.__clz30(s2), r2 = 30 * a2 - u3, d2 = l2 + 1;
            if (r2 < d2) return g2.__absoluteLess(_3);
            if (r2 > d2) return g2.__absoluteGreater(_3);
            var h2 = 1048576, b2 = 1048576 | 1048575 & g2.__kBitConversionInts[g2.__kBitConversionIntHigh], m2 = g2.__kBitConversionInts[g2.
            __kBitConversionIntLow], c2 = 20, v2 = 29 - u3;
            if (v2 !== (0 | (r2 - 1) % 30)) throw new Error("implementation bug");
            var y2, f3 = 0;
            if (v2 < c2) {
              var k2 = c2 - v2;
              f3 = k2 + 32, y2 = b2 >>> k2, b2 = b2 << 32 - k2 | m2 >>> k2, m2 <<= 32 - k2;
            } else if (v2 === c2) f3 = 32, y2 = b2, b2 = m2, m2 = 0;
            else {
              var D4 = v2 - c2;
              f3 = 32 - D4, y2 = b2 << D4 | m2 >>> 32 - D4, b2 = m2 << D4, m2 = 0;
            }
            if (s2 >>>= 0, y2 >>>= 0, s2 > y2) return g2.__absoluteGreater(_3);
            if (s2 < y2) return g2.__absoluteLess(_3);
            for (var p2 = a2 - 2; 0 <= p2; p2--) {
              0 < f3 ? (f3 -= 30, y2 = b2 >>> 2, b2 = b2 << 30 | m2 >>> 2, m2 <<= 30) : y2 = 0;
              var B2 = e3.__unsignedDigit(p2);
              if (B2 > y2) return g2.__absoluteGreater(_3);
              if (B2 < y2) return g2.__absoluteLess(_3);
            }
            if (0 !== b2 || 0 !== m2) {
              if (0 === f3) throw new Error("implementation bug");
              return g2.__absoluteLess(_3);
            }
            return 0;
          } }, { key: "__equalToNumber", value: function _3(e3, i3) {
            return g2.__isOneDigitInt(i3) ? 0 === i3 ? 0 === e3.length : 1 === e3.length && e3.sign === 0 > i3 && e3.__unsignedDigit(
            0) === t2(i3) : 0 === g2.__compareToDouble(e3, i3);
          } }, { key: "__comparisonResultToBool", value: function i3(e3, t3) {
            return 0 === t3 ? 0 > e3 : 1 === t3 ? 0 >= e3 : 2 === t3 ? 0 < e3 : 3 === t3 ? 0 <= e3 : void 0;
          } }, { key: "__compare", value: function _3(e3, t3, i3) {
            if (e3 = g2.__toPrimitive(e3), t3 = g2.__toPrimitive(t3), "string" == typeof e3 && "string" == typeof t3) switch (i3) {
              case 0:
                return e3 < t3;
              case 1:
                return e3 <= t3;
              case 2:
                return e3 > t3;
              case 3:
                return e3 >= t3;
            }
            if (g2.__isBigInt(e3) && "string" == typeof t3) return t3 = g2.__fromString(t3), null !== t3 && g2.__comparisonResultToBool(
            g2.__compareToBigInt(e3, t3), i3);
            if ("string" == typeof e3 && g2.__isBigInt(t3)) return e3 = g2.__fromString(e3), null !== e3 && g2.__comparisonResultToBool(
            g2.__compareToBigInt(e3, t3), i3);
            if (e3 = g2.__toNumeric(e3), t3 = g2.__toNumeric(t3), g2.__isBigInt(e3)) {
              if (g2.__isBigInt(t3)) return g2.__comparisonResultToBool(g2.__compareToBigInt(e3, t3), i3);
              if ("number" != typeof t3) throw new Error("implementation bug");
              return g2.__comparisonResultToBool(g2.__compareToNumber(e3, t3), i3);
            }
            if ("number" != typeof e3) throw new Error("implementation bug");
            if (g2.__isBigInt(t3)) return g2.__comparisonResultToBool(g2.__compareToNumber(t3, e3), 2 ^ i3);
            if ("number" != typeof t3) throw new Error("implementation bug");
            return 0 === i3 ? e3 < t3 : 1 === i3 ? e3 <= t3 : 2 === i3 ? e3 > t3 : 3 === i3 ? e3 >= t3 : void 0;
          } }, { key: "__absoluteAdd", value: function n2(e3, t3, _3) {
            if (e3.length < t3.length) return g2.__absoluteAdd(t3, e3, _3);
            if (0 === e3.length) return e3;
            if (0 === t3.length) return e3.sign === _3 ? e3 : g2.unaryMinus(e3);
            var o2 = e3.length;
            (0 === e3.__clzmsd() || t3.length === e3.length && 0 === t3.__clzmsd()) && o2++;
            for (var l2, a2 = new g2(o2, _3), s2 = 0, u3 = 0; u3 < t3.length; u3++) l2 = e3.__digit(u3) + t3.__digit(u3) +
            s2, s2 = l2 >>> 30, a2.__setDigit(u3, 1073741823 & l2);
            for (; u3 < e3.length; u3++) {
              var d2 = e3.__digit(u3) + s2;
              s2 = d2 >>> 30, a2.__setDigit(u3, 1073741823 & d2);
            }
            return u3 < a2.length && a2.__setDigit(u3, s2), a2.__trim();
          } }, { key: "__absoluteSub", value: function n2(e3, t3, _3) {
            if (0 === e3.length) return e3;
            if (0 === t3.length) return e3.sign === _3 ? e3 : g2.unaryMinus(e3);
            for (var o2, l2 = new g2(e3.length, _3), a2 = 0, s2 = 0; s2 < t3.length; s2++) o2 = e3.__digit(s2) - t3.__digit(
            s2) - a2, a2 = 1 & o2 >>> 30, l2.__setDigit(s2, 1073741823 & o2);
            for (; s2 < e3.length; s2++) {
              var u3 = e3.__digit(s2) - a2;
              a2 = 1 & u3 >>> 30, l2.__setDigit(s2, 1073741823 & u3);
            }
            return l2.__trim();
          } }, { key: "__absoluteAddOne", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null, o2 = e3.length;
            null === n2 ? n2 = new g2(o2, t3) : n2.sign = t3;
            for (var l2, a2 = 1, s2 = 0; s2 < o2; s2++) l2 = e3.__digit(s2) + a2, a2 = l2 >>> 30, n2.__setDigit(s2, 1073741823 &
            l2);
            return 0 !== a2 && n2.__setDigitGrow(o2, 1), n2;
          } }, { key: "__absoluteSubOne", value: function _3(e3, t3) {
            var n2 = e3.length;
            t3 = t3 || n2;
            for (var o2, l2 = new g2(t3, false), a2 = 1, s2 = 0; s2 < n2; s2++) o2 = e3.__digit(s2) - a2, a2 = 1 & o2 >>>
            30, l2.__setDigit(s2, 1073741823 & o2);
            if (0 !== a2) throw new Error("implementation bug");
            for (var u3 = n2; u3 < t3; u3++) l2.__setDigit(u3, 0);
            return l2;
          } }, { key: "__absoluteAnd", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null, o2 = e3.length, l2 = t3.length,
            a2 = l2;
            if (o2 < l2) {
              a2 = o2;
              var s2 = e3, u3 = o2;
              e3 = t3, o2 = l2, t3 = s2, l2 = u3;
            }
            var r2 = a2;
            null === n2 ? n2 = new g2(r2, false) : r2 = n2.length;
            for (var d2 = 0; d2 < a2; d2++) n2.__setDigit(d2, e3.__digit(d2) & t3.__digit(d2));
            for (; d2 < r2; d2++) n2.__setDigit(d2, 0);
            return n2;
          } }, { key: "__absoluteAndNot", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null, o2 = e3.length, l2 = t3.length,
            a2 = l2;
            o2 < l2 && (a2 = o2);
            var s2 = o2;
            null === n2 ? n2 = new g2(s2, false) : s2 = n2.length;
            for (var u3 = 0; u3 < a2; u3++) n2.__setDigit(u3, e3.__digit(u3) & ~t3.__digit(u3));
            for (; u3 < o2; u3++) n2.__setDigit(u3, e3.__digit(u3));
            for (; u3 < s2; u3++) n2.__setDigit(u3, 0);
            return n2;
          } }, { key: "__absoluteOr", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null, o2 = e3.length, l2 = t3.length,
            a2 = l2;
            if (o2 < l2) {
              a2 = o2;
              var s2 = e3, u3 = o2;
              e3 = t3, o2 = l2, t3 = s2, l2 = u3;
            }
            var r2 = o2;
            null === n2 ? n2 = new g2(r2, false) : r2 = n2.length;
            for (var d2 = 0; d2 < a2; d2++) n2.__setDigit(d2, e3.__digit(d2) | t3.__digit(d2));
            for (; d2 < o2; d2++) n2.__setDigit(d2, e3.__digit(d2));
            for (; d2 < r2; d2++) n2.__setDigit(d2, 0);
            return n2;
          } }, { key: "__absoluteXor", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null, o2 = e3.length, l2 = t3.length,
            a2 = l2;
            if (o2 < l2) {
              a2 = o2;
              var s2 = e3, u3 = o2;
              e3 = t3, o2 = l2, t3 = s2, l2 = u3;
            }
            var r2 = o2;
            null === n2 ? n2 = new g2(r2, false) : r2 = n2.length;
            for (var d2 = 0; d2 < a2; d2++) n2.__setDigit(d2, e3.__digit(d2) ^ t3.__digit(d2));
            for (; d2 < o2; d2++) n2.__setDigit(d2, e3.__digit(d2));
            for (; d2 < r2; d2++) n2.__setDigit(d2, 0);
            return n2;
          } }, { key: "__absoluteCompare", value: function _3(e3, t3) {
            var n2 = e3.length - t3.length;
            if (0 != n2) return n2;
            for (var o2 = e3.length - 1; 0 <= o2 && e3.__digit(o2) === t3.__digit(o2); ) o2--;
            return 0 > o2 ? 0 : e3.__unsignedDigit(o2) > t3.__unsignedDigit(o2) ? 1 : -1;
          } }, { key: "__multiplyAccumulate", value: function o2(e3, t3, _3, n2) {
            if (0 !== t3) {
              for (var l2 = 32767 & t3, a2 = t3 >>> 15, s2 = 0, u3 = 0, r2 = 0; r2 < e3.length; r2++, n2++) {
                var d2 = _3.__digit(n2), h2 = e3.__digit(r2), b2 = 32767 & h2, m2 = h2 >>> 15, c2 = g2.__imul(b2, l2), v2 = g2.
                __imul(b2, a2), y2 = g2.__imul(m2, l2), f3 = g2.__imul(m2, a2);
                d2 += u3 + c2 + s2, s2 = d2 >>> 30, d2 &= 1073741823, d2 += ((32767 & v2) << 15) + ((32767 & y2) << 15),
                s2 += d2 >>> 30, u3 = f3 + (v2 >>> 15) + (y2 >>> 15), _3.__setDigit(n2, 1073741823 & d2);
              }
              for (; 0 !== s2 || 0 !== u3; n2++) {
                var k2 = _3.__digit(n2);
                k2 += s2 + u3, u3 = 0, s2 = k2 >>> 30, _3.__setDigit(n2, 1073741823 & k2);
              }
            }
          } }, { key: "__internalMultiplyAdd", value: function a2(e3, t3, _3, o2, l2) {
            for (var s2 = _3, u3 = 0, d2 = 0; d2 < o2; d2++) {
              var h2 = e3.__digit(d2), b2 = g2.__imul(32767 & h2, t3), m2 = g2.__imul(h2 >>> 15, t3), c2 = b2 + ((32767 &
              m2) << 15) + u3 + s2;
              s2 = c2 >>> 30, u3 = m2 >>> 15, l2.__setDigit(d2, 1073741823 & c2);
            }
            if (l2.length > o2) for (l2.__setDigit(o2++, s2 + u3); o2 < l2.length; ) l2.__setDigit(o2++, 0);
            else if (0 !== s2 + u3) throw new Error("implementation bug");
          } }, { key: "__absoluteDivSmall", value: function _3(e3, t3) {
            var n2 = 2 < arguments.length && void 0 !== arguments[2] ? arguments[2] : null;
            null === n2 && (n2 = new g2(e3.length, false));
            for (var o2 = 0, l2 = 2 * e3.length - 1; 0 <= l2; l2 -= 2) {
              var a2 = (o2 << 15 | e3.__halfDigit(l2)) >>> 0, s2 = 0 | a2 / t3;
              o2 = 0 | a2 % t3, a2 = (o2 << 15 | e3.__halfDigit(l2 - 1)) >>> 0;
              var u3 = 0 | a2 / t3;
              o2 = 0 | a2 % t3, n2.__setDigit(l2 >>> 1, s2 << 15 | u3);
            }
            return n2;
          } }, { key: "__absoluteModSmall", value: function _3(e3, t3) {
            for (var n2, o2 = 0, l2 = 2 * e3.length - 1; 0 <= l2; l2--) n2 = (o2 << 15 | e3.__halfDigit(l2)) >>> 0, o2 =
            0 | n2 % t3;
            return o2;
          } }, { key: "__absoluteDivLarge", value: function o2(e3, t3, i3, _3) {
            var l2 = t3.__halfDigitLength(), n2 = t3.length, a2 = e3.__halfDigitLength() - l2, s2 = null;
            i3 && (s2 = new g2(a2 + 2 >>> 1, false), s2.__initializeDigits());
            var r2 = new g2(l2 + 2 >>> 1, false);
            r2.__initializeDigits();
            var d2 = g2.__clz15(t3.__halfDigit(l2 - 1));
            0 < d2 && (t3 = g2.__specialLeftShift(t3, d2, 0));
            for (var h2 = g2.__specialLeftShift(e3, d2, 1), u3 = t3.__halfDigit(l2 - 1), b2 = 0, m2 = a2; 0 <= m2; m2--) {
              var v2 = 32767, y2 = h2.__halfDigit(m2 + l2);
              if (y2 !== u3) {
                var f3 = (y2 << 15 | h2.__halfDigit(m2 + l2 - 1)) >>> 0;
                v2 = 0 | f3 / u3;
                for (var k2 = 0 | f3 % u3, D4 = t3.__halfDigit(l2 - 2), p2 = h2.__halfDigit(m2 + l2 - 2); g2.__imul(v2, D4) >>>
                0 > (k2 << 16 | p2) >>> 0 && (v2--, k2 += u3, !(32767 < k2)); ) ;
              }
              g2.__internalMultiplyAdd(t3, v2, 0, n2, r2);
              var B2 = h2.__inplaceSub(r2, m2, l2 + 1);
              0 !== B2 && (B2 = h2.__inplaceAdd(t3, m2, l2), h2.__setHalfDigit(m2 + l2, 32767 & h2.__halfDigit(m2 + l2) +
              B2), v2--), i3 && (1 & m2 ? b2 = v2 << 15 : s2.__setDigit(m2 >>> 1, b2 | v2));
            }
            if (_3) return h2.__inplaceRightShift(d2), i3 ? { quotient: s2, remainder: h2 } : h2;
            if (i3) return s2;
            throw new Error("unreachable");
          } }, { key: "__clz15", value: function t3(e3) {
            return g2.__clz30(e3) - 15;
          } }, { key: "__specialLeftShift", value: function o2(e3, t3, _3) {
            var l2 = e3.length, n2 = l2 + _3, a2 = new g2(n2, false);
            if (0 === t3) {
              for (var s2 = 0; s2 < l2; s2++) a2.__setDigit(s2, e3.__digit(s2));
              return 0 < _3 && a2.__setDigit(l2, 0), a2;
            }
            for (var u3, r2 = 0, h2 = 0; h2 < l2; h2++) u3 = e3.__digit(h2), a2.__setDigit(h2, 1073741823 & u3 << t3 | r2),
            r2 = u3 >>> 30 - t3;
            return 0 < _3 && a2.__setDigit(l2, r2), a2;
          } }, { key: "__leftShiftByAbsolute", value: function _3(e3, t3) {
            var n2 = g2.__toShiftAmount(t3);
            if (0 > n2) throw new RangeError("BigInt too big");
            var o2 = 0 | n2 / 30, l2 = n2 % 30, a2 = e3.length, s2 = 0 !== l2 && 0 != e3.__digit(a2 - 1) >>> 30 - l2, u3 = a2 +
            o2 + (s2 ? 1 : 0), r2 = new g2(u3, e3.sign);
            if (0 === l2) {
              for (var h2 = 0; h2 < o2; h2++) r2.__setDigit(h2, 0);
              for (; h2 < u3; h2++) r2.__setDigit(h2, e3.__digit(h2 - o2));
            } else {
              for (var b2 = 0, m2 = 0; m2 < o2; m2++) r2.__setDigit(m2, 0);
              for (var c2, v2 = 0; v2 < a2; v2++) c2 = e3.__digit(v2), r2.__setDigit(v2 + o2, 1073741823 & c2 << l2 | b2),
              b2 = c2 >>> 30 - l2;
              if (s2) r2.__setDigit(a2 + o2, b2);
              else if (0 !== b2) throw new Error("implementation bug");
            }
            return r2.__trim();
          } }, { key: "__rightShiftByAbsolute", value: function _3(e3, t3) {
            var n2 = e3.length, o2 = e3.sign, l2 = g2.__toShiftAmount(t3);
            if (0 > l2) return g2.__rightShiftByMaximum(o2);
            var a2 = 0 | l2 / 30, s2 = l2 % 30, u3 = n2 - a2;
            if (0 >= u3) return g2.__rightShiftByMaximum(o2);
            var r2 = false;
            if (o2) {
              var h2 = (1 << s2) - 1;
              if (0 != (e3.__digit(a2) & h2)) r2 = true;
              else for (var b2 = 0; b2 < a2; b2++) if (0 !== e3.__digit(b2)) {
                r2 = true;
                break;
              }
            }
            if (r2 && 0 === s2) {
              var m2 = e3.__digit(n2 - 1), c2 = 0 == ~m2;
              c2 && u3++;
            }
            var v2 = new g2(u3, o2);
            if (0 === s2) {
              v2.__setDigit(u3 - 1, 0);
              for (var y2 = a2; y2 < n2; y2++) v2.__setDigit(y2 - a2, e3.__digit(y2));
            } else {
              for (var f3, k2 = e3.__digit(a2) >>> s2, D4 = n2 - a2 - 1, p2 = 0; p2 < D4; p2++) f3 = e3.__digit(p2 + a2 +
              1), v2.__setDigit(p2, 1073741823 & f3 << 30 - s2 | k2), k2 = f3 >>> s2;
              v2.__setDigit(D4, k2);
            }
            return r2 && (v2 = g2.__absoluteAddOne(v2, true, v2)), v2.__trim();
          } }, { key: "__rightShiftByMaximum", value: function t3(e3) {
            return e3 ? g2.__oneDigit(1, true) : g2.__zero();
          } }, { key: "__toShiftAmount", value: function t3(e3) {
            if (1 < e3.length) return -1;
            var i3 = e3.__unsignedDigit(0);
            return i3 > g2.__kMaxLengthBits ? -1 : i3;
          } }, { key: "__toPrimitive", value: function t3(e3) {
            var i3 = 1 < arguments.length && void 0 !== arguments[1] ? arguments[1] : "default";
            if ("object" !== p(e3)) return e3;
            if (e3.constructor === g2) return e3;
            if ("undefined" != typeof Symbol && "symbol" === p(Symbol.toPrimitive) && e3[Symbol.toPrimitive]) {
              var _3 = e3[Symbol.toPrimitive](i3);
              if ("object" !== p(_3)) return _3;
              throw new TypeError("Cannot convert object to primitive value");
            }
            var n2 = e3.valueOf;
            if (n2) {
              var o2 = n2.call(e3);
              if ("object" !== p(o2)) return o2;
            }
            var l2 = e3.toString;
            if (l2) {
              var a2 = l2.call(e3);
              if ("object" !== p(a2)) return a2;
            }
            throw new TypeError("Cannot convert object to primitive value");
          } }, { key: "__toNumeric", value: function t3(e3) {
            return g2.__isBigInt(e3) ? e3 : +e3;
          } }, { key: "__isBigInt", value: function t3(e3) {
            return "object" === p(e3) && null !== e3 && e3.constructor === g2;
          } }, { key: "__truncateToNBits", value: function _3(e3, t3) {
            for (var n2 = 0 | (e3 + 29) / 30, o2 = new g2(n2, t3.sign), l2 = n2 - 1, a2 = 0; a2 < l2; a2++) o2.__setDigit(
            a2, t3.__digit(a2));
            var s2 = t3.__digit(l2);
            if (0 != e3 % 30) {
              var u3 = 32 - e3 % 30;
              s2 = s2 << u3 >>> u3;
            }
            return o2.__setDigit(l2, s2), o2.__trim();
          } }, { key: "__truncateAndSubFromPowerOfTwo", value: function n2(e3, t3, _3) {
            for (var o2 = Math.min, l2, a2 = 0 | (e3 + 29) / 30, s2 = new g2(a2, _3), u3 = 0, d2 = a2 - 1, h2 = 0, b2 = o2(
            d2, t3.length); u3 < b2; u3++) l2 = 0 - t3.__digit(u3) - h2, h2 = 1 & l2 >>> 30, s2.__setDigit(u3, 1073741823 &
            l2);
            for (; u3 < d2; u3++) s2.__setDigit(u3, 0 | 1073741823 & -h2);
            var m2, c2 = d2 < t3.length ? t3.__digit(d2) : 0, v2 = e3 % 30;
            if (0 === v2) m2 = 0 - c2 - h2, m2 &= 1073741823;
            else {
              var y2 = 32 - v2;
              c2 = c2 << y2 >>> y2;
              var f3 = 1 << 32 - y2;
              m2 = f3 - c2 - h2, m2 &= f3 - 1;
            }
            return s2.__setDigit(d2, m2), s2.__trim();
          } }, { key: "__digitPow", value: function i3(e3, t3) {
            for (var _3 = 1; 0 < t3; ) 1 & t3 && (_3 *= e3), t3 >>>= 1, e3 *= e3;
            return _3;
          } }, { key: "__detectBigEndian", value: function e3() {
            return g2.__kBitConversionDouble[0] = -0, 0 !== g2.__kBitConversionInts[0];
          } }, { key: "__isOneDigitInt", value: function t3(e3) {
            return (1073741823 & e3) === e3;
          } }]);
        })(S7(Array));
        return C.__kMaxLength = 33554432, C.__kMaxLengthBits = C.__kMaxLength << 5, C.__kMaxBitsPerChar = [0, 0, 32, 51,
        64, 75, 83, 90, 96, 102, 107, 111, 115, 119, 122, 126, 128, 131, 134, 136, 139, 141, 143, 145, 147, 149, 151, 153,
        154, 156, 158, 159, 160, 162, 163, 165, 166], C.__kBitsPerCharTableShift = 5, C.__kBitsPerCharTableMultiplier = 1 <<
        C.__kBitsPerCharTableShift, C.__kConversionChars = ["0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "\
c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"], C.
        __kBitConversionBuffer = new ArrayBuffer(8), C.__kBitConversionDouble = new Float64Array(C.__kBitConversionBuffer),
        C.__kBitConversionInts = new Int32Array(C.__kBitConversionBuffer), C.__kBitConversionIntHigh = C.__detectBigEndian() ?
        0 : 1, C.__kBitConversionIntLow = C.__detectBigEndian() ? 1 : 0, C.__clz30 = t ? function(e2) {
          return t(e2) - 2;
        } : function(e2) {
          var t2 = Math.LN2, i2 = Math.log;
          return 0 === e2 ? 30 : 0 | 29 - (0 | i2(e2 >>> 0) / t2);
        }, C.__imul = e || function(e2, t2) {
          return 0 | e2 * t2;
        }, C;
      });
    }
  });

  // upstream/visualizers/src/ns.ts
  var ns_exports = {};
  __export(ns_exports, {
    A: function() {
      return A;
    }
  });
  var A;
  var init_ns = __esm({
    "upstream/visualizers/src/ns.ts": function() {
      A = {};
    }
  });

  // upstream/visualizers/src/trig-wasm.ts
  var TRIG_WASM;
  var init_trig_wasm = __esm({
    "upstream/visualizers/src/trig-wasm.ts": function() {
      TRIG_WASM = "AGFzbQEAAAABJwdgAnx8AXxgAXwBfGADfHx8AXxgAnx/AGADf39/AX9gAAF/YAF/AAMODQICAQMAAAAEAQUBBgAFAwEAAAYXA3wBR\
AAAAAAAAAAAC38BQQALfwFBAAsHTQkDZm1hAAADc2luAAgDY29zAAoGc2luY29zAAMHc2luY29zTgAHCGF0YW5Jbml0AAsFYXRhbjIADAhoZWFwQmFzZQAJB\
m1lbW9yeQIACrgbDYMBAQV8IAIgACABoiIEoCIDmSIFRHKgrmGw8rgDZARAIAUgBUQBAAAAAACgPKIiBqAgBaEhByAFIAUgBqGhIgUgByAFIAdjG0RM/////\
//fP6IgAiADIAMgAqEiBaGhIAQgBaGgmSAEmUQBAAAAAACgPKKgZARAIAMPCwsgACABIAIQAQuKAgIBfgR8IAAgAEQAAAACAACgQaIiBCAEIAChoSIFoSEGI\
AEgAUQAAAACAACgQaIiBCAEIAGhoSIEoSEHIAUgBKIgACABoiIAoSAFIAeioCAGIASioCAGIAeioCEBIAIgAKAiBCACoSEFIAIgBCAFoaEgACAFoaAiACABo\
CICIAChIQUgBCACoCEGIAAgAiAFoaEgASAFoaAiAEQAAAAAAAAAAGEEQCAGDwsgBiAGIAQgBiAGIAShIgGhoSACIAGhoEQBAAAAAADwP6KgYgR8IAQgAr0iA\
0IBg1AEfCADQgF8IANCAX0gAEQAAAAAAAAAAGQgAkQAAAAAAAAAAGRGG78FIAILoAUgBgsLmQIBBXwgAESDyMltMF/kP6IiA0QAAAAAAAA4Q6BEAAAAAAAAO\
MOgIQEgAyABoSICRAAAAAAAAAAAYwRAIAKaIQILIANEzOiCSsCSsDyiIgNEAAAAAAAA4D+gIAJkIAJEAAAAAAAA4D8gA6FkcQRAIABEg8jJbTBf5D9EAAAAA\
AAAOEMQAEQAAAAAAAA4w6AhAQsgAfwCQQNxJAEgACABRAAAAFD7Ifk/oqEgAUQAAABgtBBRPqKhIgMgAUQAXBQzJqaRPKIiAKEhBCABmiICRABcFDMmppE8I\
AMQACEFIAJEwEkgJZqDezkgBCAFoSADIAShIAChoCABRAAAADAmppE8oiAAoSABRAAAAADgoug6oqChEAAkACAFC4cDAgJ/BHwgAJkiBEQYLURU+yHpP2QEQ\
CAEEAIiBSAFoiEEIAUgBSAEoiIGmkRVVVVVVVXFvyAEIwAiB0QAAAAAAADgP6IgBkS4O6T5suDlPSAERKffL7QA5lq+EAAgBEQB3mx54x3HPhAAIAREXD7oG\
aABKr8QACAERLMLEREREYE/EACioaIgB6EQAaEhBiABRKeKJUfbB6m9IARE7C44kLbuIT4QACAERHtmf6FPfpK+EAAgBESR7PQZoAH6PhAAIAREZ2nBFmzBV\
r8QACAERFVVVVVVVaU/EAAgBCAEoiAFmiAHRAAAAAAAAPA/RAAAAAAAAPA/IAREAAAAAAAA4D+iIgShIgWhIAShEAEQASAFoCIEIAYjASICQQFxIgMbIgWaI\
AUgAkECcUEARyAARAAAAAAAAAAAY0cbOQMAIAEgBiAEIAMbIgCaIAAgAkEBakECcRs5AwgFIAEgBEQYLURU+yHpP2MEfCAAIAQQBAUgACAEEAULOQMAIAEgA\
CAEEAY5AwgLC5IBACABRAAAAAAAACA/ZgRAIAAgACAAoiIBokS4O6T5suDlPSABRKffL7QA5lq+EAAgAUQB3mx54x3HPhAAIAFEXD7oGaABKr8QACABRLMLE\
REREYE/EAAgAURVVVVVVVXFvxAAIAAQAQ8LIAFEAAAAAAAAQD5mBEAgACAAoiAAoppEVVVVVVVVxT8gABABDwsgAAurAgIBfwN8IAEQAiEDIwEiAkEBcQR8R\
AAAAAAAAPA/IAMgA6IiBEQAAAAAAADgP6IiBaEhAUSniiVH2wepvSAEROwuOJC27iE+EAAgBER7Zn+hT36SvhAAIAREkez0GaAB+j4QACAERGdpwRZswVa/E\
AAgBERVVVVVVVWlPxAAIAQgBKIgA5ojAEQAAAAAAADwPyABoSAFoRABEAEgAaAFIAMgAyADIAOiIgGiIgOaRFVVVVVVVcW/IAEjACIERAAAAAAAAOA/oiADR\
Lg7pPmy4OU9IAFEp98vtADmWr4QACABRAHebHnjHcc+EAAgAURcPugZoAEqvxAAIAFEswsRERERgT8QAKKhoiAEoRABoQsiAZogASACQQJxQQBHIABEAAAAA\
AAAAABjRxsLrgEAIAFEAAAAAAAAID9mBEBEp4olR9sHqb0gACAAoiIAROwuOJC27iE+EAAgAER7Zn+hT36SvhAAIABEkez0GaAB+j4QACAARGdpwRZswVa/E\
AAgAERVVVVVVVWlPxAAIABEAAAAAAAA4L8QACAARAAAAAAAAPA/EAEPCyABRAAAAAAAAEA+ZgRAIABEAAAAAAAA4D+imiAARAAAAAAAAPA/EAEPC0QAAAAAA\
ADwPwtLAgJ/AXwDQCACIANKBEAgACADQQN0aisDACIFmUQAAAAA0BJzQWMEQCAFIAEgA0EEdGoQAwUgBEEBaiEECyADQQFqIQMMAQsLIAQLIwEBfCAAmSIBR\
BgtRFT7Iek/YwR8IAAgARAEBSAAIAEQBQsLBQBBgAgLtwICAX8DfCAAmSICRBgtRFT7Iek/ZQR8IAAgAhAGBSACEAIhAiMBIgFBAXEEfCACIAIgAiACoiIAo\
iICmkRVVVVVVVXFvyAAIwAiA0QAAAAAAADgP6IgAkS4O6T5suDlPSAARKffL7QA5lq+EAAgAEQB3mx54x3HPhAAIABEXD7oGaABKr8QACAARLMLEREREYE/E\
ACioaIgA6EQAaEFRAAAAAAAAPA/IAIgAqIiA0QAAAAAAADgP6IiBKEhAESniiVH2wepvSADROwuOJC27iE+EAAgA0R7Zn+hT36SvhAAIANEkez0GaAB+j4QA\
CADRGdpwRZswVa/EAAgA0RVVVVVVVWlPxAAIAMgA6IgApojAEQAAAAAAADwPyAAoSAEoRABEAEgAKALIgCaIAAgAUEBakECcRsLCwYAIAAkAgvZCgMGfAR+B\
38gAL1CNIinQf8PcSIMQf0HSSABvUI0iKdB/w9xIg1B/QdJcQR/IAFEAAAAAAAA8F+iRAAAAAAAAPBfoiIBvUI0iKdB/w9xIQ0gAEQAAAAAAADwX6JEAAAAA\
AAA8F+iIgC9QjSIp0H/D3EFIAwLIA1rIgxBOEoEQEQYLURU+yH5v0QYLURU+yH5PyAARAAAAAAAAAAAYxsPCyAMQWRIIAFEAAAAAAAAAABkcQRAIAxBzndIB\
HwgAEQAAAAAAAAAAKIFIAxBgnhIBHwgAEQAAAAAAAAwRqIgAaMiAb1CNIinQf8PcSIMQeQASwR8IAFEAAAAAAAAsDmiBSABmSEAQeUAIAxrQTZMBHwgAEQAA\
AAAAABwZaJB2gsgDGusQjSGv6JB4wggDGusQjSGv6OcIgBEAAAAAAAA4D+inAJ8IAC9IglCNIhC/w+DIgtC/w9RBEAgACAAoCIAIACjDAELIAlCAYYiCEKAg\
ICAgICAgIB/WARAIAAgCEKAgICAgICAgIB/UriiDAELIAlCP4ghCiALUAR+IAlCASALIAlCDIZ5fSILfYYFIAlC/////////weDQoCAgICAgIAIhAshCANAI\
AtCgAhVBEAgCEKAgICAgICACFoEfiAARAAAAAAAAAAAoiAIQoCAgICAgIAIUQ0DGiAIQoCAgICAgIAIfQUgCAtCAYYhCCALQgF9IQsMAQsLIAhCgICAgICAg\
AhaBEAgAEQAAAAAAAAAAKIgCEKAgICAgICACFENARogCEKAgICAgICACH0hCAsgCyAIQguGeSIJfSELIAggCYYhCCALQgBVBH4gCEKAgICAgICACH0gC0I0h\
oQFIAhCASALfYgLIApCP4aEvwugBUQAAAAAAAAAAAtEAQAAAAAAAACiIgCaIAAgAUQAAAAAAAAAAGMbCwUgACABowsLDwsgDEFISCABRAAAAAAAAAAAY3EEQ\
EQYLURU+yEJwEQYLURU+yEJQCAARAAAAAAAAAAAYxsPC0EAIRIgAJogACAARAAAAAAAAAAAYyIOGyIAIAGaIAEgAUQAAAAAAAAAAGMiERsiAWQEQCABIAAhA\
UEBIRIhAAsgACABoyIGRAAAAAAAALA/ZAR8IAZEAAAAAAAAcECiRAAAAAAAAOA/oPwCIhBBEGtBA3QiDSMCaisDACEHQf8HIAG9QjSIp0H/D3FrIg9BAm0iD\
EH/B2qsQjSGvyICIAGiIA8gDGtB/wdqrEI0hr8iAaIhAyACIACiIAGiIgIgA0QAAAAAAACAQaKcRAAAAAAAAGA+oiIBIBC3RAAAAAAAAHA/oiIAoqEgAyABo\
SAAoqEgAiAAIAMQAaMiASABoiEAIAGaIACaRH0tgLmSmck/RHcIVVVVVdU/EAAgAKIgASMCQYgPaiANaisDAKAQAAUgBkQ6jDDijnlFPmMEfCAGBSABQf8HI\
AG9QjSIp0H/D3FrIg1BAXUiDEH/B2qsQjSGvyIEoiANIAxrQf8HaqxCNIa/IgOiIgVEAAAAAAAAMEGinEQAAAAAAACwPqIhAiAGIAaiIgEgBqKaRMJR15IxD\
Le/IAFE68S4OYhxvD8QAJogAUTha72CJEnCPxAAmiABRKNDlpmZmck/EACaIAFEOFVVVVVV1T8QACAFmiAGIAa9QoCAgIBwg78iAaEgACAEoiADoiACIAGio\
SABIAUgAqGioRABIAWjEAEgBqALCyEAIBIEQEQYLURU+yH5PyAHoSEHRAdcFDMmppE8IAChIQALIBEEQEQAAABQ+yEJQCAHoSEHRGNiGmG0EGE+IAChIQALI\
AcgAKAiAJogACAOGws=";
    }
  });

  // upstream/visualizers/src/rand.ts
  function fma(a, b, c) {
    var p = a * b, s = c + p;
    var as = abs(s);
    if (as > 1e-290) {
      var v = s - c, se = c - (s - v) + (p - v);
      var e = PHI * as, du = as + e - as, dd2 = as - (as - e);
      if (dd2 < du)
        du = dd2;
      if (abs(se) + abs(p) * PHI < du * 0.49999999999999)
        return s;
    }
    return fmaExact(a, b, c);
  }
  function fmaExact(a, b, c) {
    var p = a * b;
    var t = SPLIT * a, ah = t - (t - a), al = a - ah;
    var u2 = SPLIT * b, bh = u2 - (u2 - b), bl = b - bh;
    var pe = ah * bh - p + ah * bl + al * bh + al * bl;
    var s = c + p, v = s - c;
    var se = c - (s - v) + (p - v);
    var z = se + pe;
    v = z - se;
    var ze = se - (z - v) + (pe - v);
    var r = s + z;
    if (ze === 0)
      return r;
    v = r - s;
    var re = s - (r - v) + (z - v);
    return r + re * 1.0000000000000002 === r ? r : fmaTie(s, z, ze);
  }
  function fmaTie(s, z, ze) {
    F64[0] = z;
    if ((U32[0] & 1) === 0) {
      if (ze > 0 === z > 0)
        U32[0]++;
      else if (U32[0] === 0) {
        U32[0] = 4294967295;
        U32[1]--;
      } else
        U32[0]--;
      z = F64[0];
    }
    return s + z;
  }
  function reduce(x) {
    if (x >= 2e7)
      return reduceBig(x);
    var q = x * TWOBYPI, n = q + SHIFTER - SHIFTER, h = q - n;
    if (h < 0)
      h = -h;
    if (h > 0.5 - q * 23e-17 && h < 0.5 + q * 23e-17)
      n = fma(x, TWOBYPI, SHIFTER) - SHIFTER;
    reg_ = n & 3;
    var rh = x - n * P1H - n * P1L;
    var t = n * PIO2_1T;
    var terr = n * T1H - t + n * T1L;
    var r5 = rh - t;
    var e4 = rh - r5 - t;
    var r = fma(-n, PIO2_1T, rh);
    RR[0] = fma(-n, PIO2_2T, r5 - r + e4 - terr);
    return r;
  }
  function atanFix(p, q, bits) {
    var d = Wmp8BigInt.add(Wmp8BigInt.multiply(p, p), Wmp8BigInt.multiply(q, q)), t = Wmp8BigInt.divide(Wmp8BigInt.leftShift(
    Wmp8BigInt.multiply(p, q), bits), d), s = t;
    for (var n = Wmp8BigInt.BigInt("1"); Wmp8BigInt.greaterThan(t, Wmp8BigInt.BigInt("0")); n = Wmp8BigInt.add(n, Wmp8BigInt.
    BigInt("1"))) {
      t = Wmp8BigInt.divide(Wmp8BigInt.multiply(Wmp8BigInt.multiply(Wmp8BigInt.multiply(Wmp8BigInt.multiply(t, Wmp8BigInt.
      BigInt("2")), n), p), p), Wmp8BigInt.multiply(Wmp8BigInt.add(Wmp8BigInt.multiply(Wmp8BigInt.BigInt("2"), n), Wmp8BigInt.
      BigInt("1")), d));
      s = Wmp8BigInt.add(s, t);
    }
    return s;
  }
  function tpiTable() {
    var B = Wmp8BigInt.BigInt("1300"), pi = Wmp8BigInt.subtract(Wmp8BigInt.multiply(Wmp8BigInt.BigInt("16"), atanFix(Wmp8BigInt.
    BigInt("1"), Wmp8BigInt.BigInt("5"), B)), Wmp8BigInt.multiply(Wmp8BigInt.BigInt("4"), atanFix(Wmp8BigInt.BigInt("1"),
    Wmp8BigInt.BigInt("239"), B)));
    var v = Wmp8BigInt.leftShift(Wmp8BigInt.divide(Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.add(Wmp8BigInt.
    BigInt("1198"), B)), pi), Wmp8BigInt.BigInt("5")), t = new Uint8Array(159);
    for (var k = 0; k < 151; k++)
      t[k] = Wmp8BigInt.toNumber(Wmp8BigInt.bitwiseAnd(Wmp8BigInt.signedRightShift(v, Wmp8BigInt.BigInt(8 * k)), Wmp8BigInt.
      BigInt("255")));
    return t;
  }
  function q64(off) {
    var v = Wmp8BigInt.BigInt("0");
    for (var k = 7; k >= 0; k--)
      v = Wmp8BigInt.bitwiseOr(Wmp8BigInt.leftShift(v, Wmp8BigInt.BigInt("8")), Wmp8BigInt.BigInt(TPI[off + k]));
    return v;
  }
  function bsr(v) {
    return v.toString(2).length - 1;
  }
  function toD(bits) {
    var dv = new DataView(new ArrayBuffer(8));
    dv.setBigUint64(0, bits);
    return dv.getFloat64(0);
  }
  function reduceBig(x) {
    if (!TPI)
      TPI = tpiTable();
    var dv = new DataView(new ArrayBuffer(8));
    dv.setFloat64(0, x);
    var bits = dv.getBigUint64(0);
    var e = Wmp8BigInt.toNumber(Wmp8BigInt.signedRightShift(bits, Wmp8BigInt.BigInt("52"))) - 1023;
    var off = 134 - (e >> 3);
    var m = Wmp8BigInt.bitwiseOr(Wmp8BigInt.bitwiseAnd(bits, Wmp8BigInt.subtract(Wmp8BigInt.leftShift(Wmp8BigInt.BigInt(
    "1"), Wmp8BigInt.BigInt("52")), Wmp8BigInt.BigInt("1"))), Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.BigInt(
    "52")));
    var p0 = Wmp8BigInt.multiply(q64(off), m), p1 = Wmp8BigInt.multiply(q64(off + 8), m), p2 = Wmp8BigInt.multiply(q64(off +
    16), m);
    var r8 = Wmp8BigInt.bitwiseAnd(p0, M64), mid = Wmp8BigInt.add(p1, Wmp8BigInt.signedRightShift(p0, Wmp8BigInt.BigInt(
    "64")));
    var r9 = Wmp8BigInt.bitwiseAnd(mid, M64), r10 = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.add(Wmp8BigInt.signedRightShift(mid,
    Wmp8BigInt.BigInt("64")), p2), M64);
    var e7 = Wmp8BigInt.BigInt(e & 7), sh = Wmp8BigInt.subtract(Wmp8BigInt.BigInt("54"), e7);
    var ip = Wmp8BigInt.signedRightShift(r10, sh), sign = Wmp8BigInt.BigInt("0");
    if (Wmp8BigInt.truthy(Wmp8BigInt.bitwiseAnd(Wmp8BigInt.signedRightShift(r10, Wmp8BigInt.subtract(sh, Wmp8BigInt.BigInt(
    "1"))), Wmp8BigInt.BigInt("1")))) {
      r10 = Wmp8BigInt.bitwiseXor(r10, M64);
      r9 = Wmp8BigInt.bitwiseXor(r9, M64);
      r8 = Wmp8BigInt.bitwiseXor(r8, M64);
      sign = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.BigInt("63"));
      ip = Wmp8BigInt.add(ip, Wmp8BigInt.BigInt("1"));
    }
    reg_ = Wmp8BigInt.toNumber(Wmp8BigInt.bitwiseAnd(ip, Wmp8BigInt.BigInt("3")));
    var c = Wmp8BigInt.add(e7, Wmp8BigInt.BigInt("10"));
    r10 = Wmp8BigInt.signedRightShift(Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r10, c), M64), c);
    var r11 = Wmp8BigInt.subtract(c, Wmp8BigInt.BigInt("64")), rc;
    if (Wmp8BigInt.equal(r10, Wmp8BigInt.BigInt("0"))) {
      r10 = r9;
      r9 = r8;
      r8 = Wmp8BigInt.BigInt("0");
      r11 = Wmp8BigInt.subtract(r11, Wmp8BigInt.BigInt("64"));
    }
    rc = Wmp8BigInt.equal(r10, Wmp8BigInt.BigInt("0")) ? Wmp8BigInt.BigInt("0") : Wmp8BigInt.BigInt(bsr(r10));
    r11 = Wmp8BigInt.add(r11, rc);
    rc = Wmp8BigInt.subtract(rc, Wmp8BigInt.BigInt("52"));
    if (Wmp8BigInt.greaterThan(rc, Wmp8BigInt.BigInt("0"))) {
      var sv = r10;
      r10 = Wmp8BigInt.signedRightShift(r10, rc);
      r9 = Wmp8BigInt.signedRightShift(r9, rc);
      r9 = Wmp8BigInt.bitwiseOr(r9, Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(sv, Wmp8BigInt.subtract(Wmp8BigInt.BigInt(
      "64"), rc)), M64));
    } else if (Wmp8BigInt.lessThan(rc, Wmp8BigInt.BigInt("0"))) {
      var ls = Wmp8BigInt.unaryMinus(rc), ax = r9;
      r10 = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r10, ls), M64);
      r9 = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r9, ls), M64);
      r10 = Wmp8BigInt.bitwiseOr(r10, Wmp8BigInt.signedRightShift(ax, Wmp8BigInt.subtract(Wmp8BigInt.BigInt("64"), ls)));
      r9 = Wmp8BigInt.bitwiseOr(r9, Wmp8BigInt.signedRightShift(r8, Wmp8BigInt.subtract(Wmp8BigInt.BigInt("64"), ls)));
    }
    r11 = Wmp8BigInt.add(r11, Wmp8BigInt.BigInt("0x3ff"));
    var hiBits = Wmp8BigInt.bitwiseOr(Wmp8BigInt.bitwiseOr(Wmp8BigInt.bitwiseAnd(r10, Wmp8BigInt.bitwiseNot(Wmp8BigInt.leftShift(
    Wmp8BigInt.BigInt("1"), Wmp8BigInt.BigInt("52")))), sign), Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r11, Wmp8BigInt.
    BigInt("52")), M64));
    var msb = Wmp8BigInt.equal(r9, Wmp8BigInt.BigInt("0")) ? Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r11, Wmp8BigInt.
    BigInt("52")), M64) : Wmp8BigInt.BigInt(bsr(r9));
    rc = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.subtract(Wmp8BigInt.BigInt("64"), msb), M64);
    r9 = Wmp8BigInt.signedRightShift(Wmp8BigInt.bitwiseAnd(Wmp8BigInt.leftShift(r9, Wmp8BigInt.bitwiseAnd(rc, Wmp8BigInt.
    BigInt("63"))), M64), Wmp8BigInt.BigInt("12"));
    rc = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.add(rc, Wmp8BigInt.BigInt("52")), M64);
    var loBits = Wmp8BigInt.bitwiseAnd(Wmp8BigInt.bitwiseOr(Wmp8BigInt.bitwiseOr(r9, sign), Wmp8BigInt.bitwiseAnd(Wmp8BigInt.
    leftShift(Wmp8BigInt.subtract(r11, rc), Wmp8BigInt.BigInt("52")), M64)), M64);
    var hi = toD(hiBits), lo = toD(loBits);
    dv.setFloat64(0, hi);
    dv.setBigUint64(0, Wmp8BigInt.bitwiseAnd(dv.getBigUint64(0), Wmp8BigInt.BigInt("0xfffffffff8000000")));
    var hh = dv.getFloat64(0), hl = hi - hh;
    var P1 = 1.5707963109016418, P22 = 15893254712295857e-24;
    var r5 = hi * PIO2_1;
    var r3 = hh * P1 - r5;
    r3 = fma(hl, P1, r3);
    r3 = fma(hh, P22, r3);
    r3 = fma(hl, P22, r3);
    var r4 = fma(hi, 6123233995736765e-32, lo * PIO2_1);
    r3 += r4;
    var r = r5 + r3;
    RR[0] = r5 - r + r3;
    return r;
  }
  function sinPoly(r, rr) {
    var x2 = r * r;
    var p = fma(fma(fma(fma(S6, x2, S5), x2, S4), x2, S3), x2, S2);
    var x3 = r * x2;
    var t = x2 * (rr * 0.5 - x3 * p) - rr;
    return r - fmaExact(-x3, S1, t);
  }
  function cosPoly(r, rr) {
    var x2 = r * r, h = x2 * 0.5;
    var t = 1 - h;
    var c = fmaExact(-r, rr, 1 - t - h);
    var p = fma(fma(fma(fma(fma(C6, x2, C5), x2, C4), x2, C3), x2, C2), x2, C1);
    return fmaExact(p, x2 * x2, c) + t;
  }
  function hi32(v) {
    F64[0] = v;
    U32[0] = 0;
    return F64[0];
  }
  function pow2(e) {
    return POW2[e + 1022];
  }
  function expo(v) {
    F64[0] = v;
    return U32[1] >>> 20 & 2047;
  }
  function subTail(q) {
    var e = expo(q), aq = abs(q);
    if (e > 100)
      return q * 7888609052210118e-46;
    var k = 0, sh = 101 - e;
    if (sh <= 54) {
      var m = aq * pow2(600) * pow2(475 - e);
      var t = floor(m / Math.pow(2, 100 - e));
      k = floor(t / 2) + t % 2;
    }
    k *= 5e-324;
    return q < 0 ? -k : k;
  }
  function ucrtAtan2(y, x) {
    if (x === 0 || y === 0 || x - x !== 0 || y - y !== 0)
      return Math.atan2(y, x);
    var ex = expo(x), ey = expo(y);
    if (ex < 1021 && ey < 1021) {
      x = x * TWO512 * TWO512;
      y = y * TWO512 * TWO512;
      ex = expo(x);
      ey = expo(y);
    }
    var d = ey - ex;
    if (d > 56)
      return y < 0 ? -P2H : P2H;
    if (d < -28 && x > 0)
      return d < -1074 ? y * 0 : d < -1022 ? subTail(y * 12676506002282294e14 / x) : y / x;
    if (d < -56 && x < 0)
      return y < 0 ? -3.141592653589793 : 3.141592653589793;
    var neg = y < 0, xneg = x < 0;
    var big = xneg ? -x : x, sml = neg ? -y : y, swp = false;
    if (sml > big) {
      var t = big;
      big = sml;
      sml = t;
      swp = true;
    }
    var u2 = sml / big, h = 0, l;
    if (u2 > 0.0625) {
      var c0 = u2 * 256 + 0.5 | 0, i = c0 - 16;
      h = ATN_HI[i];
      var c = c0 * 390625e-8;
      var e = 1023 - expo(big), e1 = e / 2 | 0, e2 = e - e1;
      var s1 = pow2(e1), s2 = pow2(e2);
      var B = s1 * big * s2, S7 = s1 * sml * s2;
      var Bh = floor(B * 33554432) / 33554432;
      var num = S7 - Bh * c - (B - Bh) * c;
      var v = num / fmaExact(S7, c, B);
      var v2 = v * v;
      l = fma(-v, fma(-v2, 0.19999918038989142, 0.33333333333224097) * v2, v + ATN_LO[i]);
    } else if (u2 < 1e-8) {
      l = u2;
    } else {
      var ne = 1023 - expo(big), sa = pow2(ne >> 1), sb = pow2(ne - (ne >> 1));
      big = big * sa * sb;
      sml = sml * sa * sb;
      var u22 = u2 * u2, bh = floor(big * 1048576) / 1048576, uh = hi32(u2);
      var r = fmaExact(-big, u2 - uh, sml - bh * uh - uh * (big - bh));
      var p = fma(-fma(-fma(-fma(-0.09002981028544979, u22, 0.11110736283514526), u22, 0.1428571356180717), u22, 0.19999999999393223),
      u22, 0.3333333333333317);
      l = fmaExact(-(u22 * u2), p, r / big) + u2;
    }
    if (swp) {
      h = P2H - h;
      l = P2L - l;
    }
    if (xneg) {
      h = PH - h;
      l = PL - l;
    }
    var res = h + l;
    return neg ? -res : res;
  }
  function ucrtSin(x) {
    var ax = abs(x);
    if (ax < PIO4) {
      if (ax >= TWO_M13) {
        var x2 = x * x;
        return fmaExact(x * x2, fma(fma(fma(fma(fma(S6, x2, S5), x2, S4), x2, S3), x2, S2), x2, S1), x);
      }
      if (ax >= TWO_M27)
        return fmaExact(-(x * x * x), 0.16666666666666666, x);
      return x;
    }
    if (!(ax <= 17976931348623157e292))
      return x - x;
    var r = reduce(ax), q = reg_;
    var y = q & 1 ? cosPoly(r, RR[0]) : sinPoly(r, RR[0]);
    return (q & 2) !== 0 !== x < 0 ? -y : y;
  }
  function ucrtCos(x) {
    var ax = abs(x);
    if (ax <= PIO4) {
      if (ax >= TWO_M13) {
        var x2 = x * x;
        var p = fma(fma(fma(fma(fma(C6, x2, C5), x2, C4), x2, C3), x2, C2), x2, C1);
        return fmaExact(fma(p, x2, -0.5), x2, 1);
      }
      if (ax >= TWO_M27)
        return fmaExact(-(x * 0.5), x, 1);
      return 1;
    }
    if (!(ax <= 17976931348623157e292))
      return x - x;
    var r = reduce(ax), q = reg_;
    var y = q & 1 ? sinPoly(r, RR[0]) : cosPoly(r, RR[0]);
    return q + 1 & 2 ? -y : y;
  }
  function ucrtSincos(x, out) {
    var ax = abs(x);
    if (ax > PIO4 && ax <= 17976931348623157e292) {
      var r = reduce(ax), q = reg_, rr = RR[0];
      var s = sinPoly(r, rr), c = cosPoly(r, rr);
      var ys = q & 1 ? c : s, yc = q & 1 ? s : c;
      out[0] = (q & 2) !== 0 !== x < 0 ? -ys : ys;
      out[1] = q + 1 & 2 ? -yc : yc;
    } else {
      out[0] = ucrtSin(x);
      out[1] = ucrtCos(x);
    }
  }
  function trigKernel() {
    if (tried)
      return K;
    tried = true;
    try {
      var bin = atob(TRIG_WASM), bytes = new Uint8Array(bin.length);
      for (var i = 0; i < bin.length; i++)
        bytes[i] = bin.charCodeAt(i);
      var k = new WebAssembly.Instance(new WebAssembly.Module(bytes), {}).exports;
      KO = k.heapBase();
      if (k.memory.buffer.byteLength < KO + 16)
        k.memory.grow(1);
      KF = new Float64Array(k.memory.buffer, KO, 2);
      KXo = KO + 16;
      KSo = KXo + 8 * CAP;
      KX = new Float64Array(k.memory.buffer, KXo, CAP);
      KS = new Float64Array(k.memory.buffer, KSo, 2 * CAP);
      var atn = KSo + 16 * CAP;
      new Float64Array(k.memory.buffer, atn, 241).set(ATN_HI);
      new Float64Array(k.memory.buffer, atn + 1928, 241).set(ATN_LO);
      k.atanInit(atn);
      ksin = k.sin;
      kcos = k.cos;
      ksc = k.sincos;
      ksn = k.sincosN;
      katan2 = k.atan2;
      K = k;
    } catch (_a) {
      K = null;
    }
    return K;
  }
  function settle() {
    on = trigMode !== "js" && trigKernel() !== null;
  }
  var seed, abs, floor, SPLIT, F64, U32, PHI, S1, S2, S3, S4, S5, S6, C1, C2, C3, C4, C5, C6, PIO4, TWO_M13, TWO_M27, TWOBYPI,
  SHIFTER, PIO2_1, PIO2_1T, PIO2_2T, RR, reg_, P1H, P1L, T1H, T1L, TPI, M64, ATN_HI, ATN_LO, P2H, P2L, PH, PL, POW2, k, sh,
  top, atn, i, TWO512, trigMode, K, tried, on, ksin, kcos, ksc, KO, KF, CAP, ksn, KXo, KSo, KX, KS, katan2, SCT;
  var init_rand = __esm({
    "upstream/visualizers/src/rand.ts": function() {
      init_ns();
      init_trig_wasm();
      seed = 1;
      A.srand = function(s) {
        seed = s | 0;
      };
      A.rand = function() {
        seed = Math.imul(seed, 214013) + 2531011 | 0;
        return seed >>> 16 & 32767;
      };
      A.randSeed = function(s) {
        if (arguments.length)
          seed = s | 0;
        return seed;
      };
      abs = Math.abs;
      floor = Math.floor;
      SPLIT = 134217729;
      F64 = new Float64Array(1);
      U32 = new Uint32Array(F64.buffer);
      PHI = 11102230246251568e-32;
      A.fma = fma;
      S1 = -0.16666666666666666;
      S2 = 0.00833333333333095;
      S3 = -19841269836761127e-20;
      S4 = 27557316103728802e-22;
      S5 = -25051132068021698e-24;
      S6 = 15918144304485914e-26;
      C1 = 0.041666666666666664;
      C2 = -0.0013888888888887398;
      C3 = 24801587298767044e-21;
      C4 = -2755731727234489e-22;
      C5 = 20876146382372144e-25;
      C6 = -1138263981623609e-26;
      PIO4 = 0.7853981633974483;
      TWO_M13 = 1220703125e-13;
      TWO_M27 = 7450580596923828e-24;
      TWOBYPI = 0.6366197723675814;
      SHIFTER = 6755399441055744;
      PIO2_1 = 1.5707963267948966;
      PIO2_1T = 6123233995736757e-32;
      PIO2_2T = 8478427660368898e-47;
      RR = new Float64Array(1);
      reg_ = 0;
      P1H = 1.5707963109016418;
      P1L = 15893254712295857e-24;
      T1H = 6123233932053594e-32;
      T1L = 6368316315668184e-40;
      TPI = null;
      M64 = Wmp8BigInt.subtract(Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.BigInt("64")), Wmp8BigInt.BigInt(
      "1"));
      ATN_HI = new Float64Array(241);
      ATN_LO = new Float64Array(241);
      P2H = 1.5707963267948966;
      P2L = 6123233995736766e-32;
      PH = 3.1415926218032837;
      PL = 3178650954705639e-23;
      POW2 = new Float64Array(2046);
      POW2[1022] = 1;
      for (k = 1; k <= 1023; k++) {
        POW2[1022 + k] = POW2[1021 + k] * 2;
        if (k < 1023)
          POW2[1022 - k] = POW2[1023 - k] / 2;
      }
      for (atn = atanFix(Wmp8BigInt.BigInt("16"), Wmp8BigInt.BigInt("256"), Wmp8BigInt.BigInt("120")), i = 16; i <= 256; atn =
      Wmp8BigInt.add(atn, atanFix(Wmp8BigInt.BigInt("256"), Wmp8BigInt.BigInt(65536 + i * (i + 1)), Wmp8BigInt.BigInt("1\
20"))), i++) {
        sh = bsr(atn) - 73, top = Wmp8BigInt.signedRightShift(atn, Wmp8BigInt.BigInt(sh));
        ATN_HI[i - 16] = Wmp8BigInt.toNumber(Wmp8BigInt.signedRightShift(top, Wmp8BigInt.BigInt("53"))) * pow2(sh - 67);
        ATN_LO[i - 16] = Wmp8BigInt.toNumber(Wmp8BigInt.bitwiseAnd(top, Wmp8BigInt.subtract(Wmp8BigInt.leftShift(Wmp8BigInt.
        BigInt("1"), Wmp8BigInt.BigInt("53")), Wmp8BigInt.BigInt("1")))) * pow2(sh - 120);
      }
      TWO512 = 13407807929942597e138;
      trigMode = "auto";
      K = null;
      tried = false;
      on = false;
      ksin = ucrtSin;
      kcos = ucrtCos;
      ksc = function() {
      };
      KO = 0;
      KF = F64;
      CAP = 2048;
      ksn = function() {
        return 0;
      };
      KXo = 0;
      KSo = 0;
      KX = F64;
      KS = F64;
      katan2 = ucrtAtan2;
      Object.defineProperty(A, "trigMode", {
        enumerable: true,
        get: function() {
          return trigMode;
        },
        set: function(m) {
          if (m === "wasm" && !trigKernel())
            throw new Error("trig: the WebAssembly sin/cos is unavailable here");
          trigMode = m;
          settle();
        }
      });
      A.sin = function(x) {
        if (on) {
          if (x < 2e7 && x > -2e7)
            return ksin(x);
        } else if (!tried && trigMode !== "js")
          settle();
        return ucrtSin(x);
      };
      A.cos = function(x) {
        if (on) {
          if (x < 2e7 && x > -2e7)
            return kcos(x);
        } else if (!tried && trigMode !== "js")
          settle();
        return ucrtCos(x);
      };
      A.sincos = function(x, out) {
        if (on) {
          if (x < 2e7 && x > -2e7) {
            ksc(x, KO);
            out[0] = KF[0];
            out[1] = KF[1];
            return;
          }
        } else if (!tried && trigMode !== "js")
          settle();
        ucrtSincos(x, out);
      };
      SCT = new Float64Array(2);
      A.sincosN = function(x, n, out) {
        var i;
        if (!on && !tried && trigMode !== "js")
          settle();
        if (!on) {
          for (i = 0; i < n; i++) {
            ucrtSincos(x[i], SCT);
            out[2 * i] = SCT[0];
            out[2 * i + 1] = SCT[1];
          }
          return;
        }
        for (var i0 = 0; i0 < n; i0 += CAP) {
          var m = n - i0 < CAP ? n - i0 : CAP, k;
          for (k = 0; k < m; k++)
            KX[k] = x[i0 + k];
          var left = ksn(KXo, KSo, m);
          for (k = 0; k < 2 * m; k++)
            out[2 * i0 + k] = KS[k];
          if (left > 0) {
            for (k = 0; k < m; k++) {
              var v = x[i0 + k];
              if (!(v < 2e7 && v > -2e7)) {
                ucrtSincos(v, SCT);
                out[2 * (i0 + k)] = SCT[0];
                out[2 * (i0 + k) + 1] = SCT[1];
              }
            }
          }
        }
      };
      A.atan2 = function(y, x) {
        if (on) {
          if (x !== 0 && y !== 0 && x - x === 0 && y - y === 0)
            return katan2(y, x);
        } else if (!tried && trigMode !== "js")
          settle();
        return ucrtAtan2(y, x);
      };
    }
  });

  // upstream/visualizers/src/effect.ts
  var __extends, Effect, WarpKernel;
  var init_effect = __esm({
    "upstream/visualizers/src/effect.ts": function() {
      init_ns();
      __extends = /* @__PURE__ */ (function() {
        var extendStatics = function(d, b) {
          extendStatics = Object.setPrototypeOf || { __proto__: [] } instanceof Array && function(d2, b2) {
            d2.__proto__ = b2;
          } || function(d2, b2) {
            for (var p in b2) if (Object.prototype.hasOwnProperty.call(b2, p)) d2[p] = b2[p];
          };
          return extendStatics(d, b);
        };
        return function(d, b) {
          if (typeof b !== "function" && b !== null)
            throw new TypeError("Class extends value " + String(b) + " is not a constructor or null");
          extendStatics(d, b);
          function __() {
            this.constructor = d;
          }
          d.prototype = b === null ? Object.create(b) : (__.prototype = b.prototype, new __());
        };
      })();
      A.makeSurface = function(w, h, fill) {
        var px = new Uint32Array(w * h);
        if (fill)
          px.fill(fill >>> 0);
        return { w: w, h: h, px: px };
      };
      Effect = (function() {
        function Effect3() {
          this.prob = 1;
          this.chosen = false;
          this.state = 0;
          this.stateFrames = 1;
          this.transitionLen = 1;
          this.nameId = 0;
          this.name = "Unnamed Effect";
          this.hasAlt = false;
          this.traceId = 6;
          this.category = 5;
          this.weight = 1;
          this.w = 0;
          this.h = 0;
        }
        Effect3.prototype.setSize = function(w, h) {
          this.w = w;
          this.h = h;
        };
        Effect3.prototype.hardInit = function(ctx) {
        };
        Effect3.prototype.randomize = function() {
        };
        Effect3.prototype.altRender = function(ctx) {
        };
        Effect3.prototype.render = function(ctx) {
        };
        return Effect3;
      })();
      WarpKernel = (function(_super) {
        __extends(WarpKernel2, _super);
        function WarpKernel2() {
          var _this = _super.call(this) || this;
          _this.chainable = true;
          _this.instantTransition = false;
          _this.identityFallback = true;
          _this.fallbackX = 0;
          _this.fallbackY = 0;
          return _this;
        }
        WarpKernel2.prototype.map = function(p) {
        };
        return WarpKernel2;
      })(Effect);
      A.Effect = Effect;
      A.WarpKernel = WarpKernel;
    }
  });

  // upstream/visualizers/src/bars-wasm.ts
  var BARS_WASM;
  var init_bars_wasm = __esm({
    "upstream/visualizers/src/bars-wasm.ts": function() {
      BARS_WASM = "AGFzbQEAAAABHgNgA39/fwBgAAF/YBB/f39/f39/f39/f39/f3x/AAMEAwABAgUDAQAAByMECGhlYXBCYXNlAAEEZHJhdwACBHNpb\
msAAAZtZW1vcnkCAAqfDANBAgF/AnsgAv0RIQUDQCABIANKBEAgACADQQJ0aiIC/QAEACEEIAIgBCAEIAX9Ov2uAf0LBAAgA0EEaiEDDAELCwsFAEGACAvUC\
wESfwNAIBtBEEgEfyAEIBtBAnRqKAIAtyAOYgVBAAsEQCAbQQFqIRsMAQsLA0AgEEEQSARAIBpBASAQdHIgGiAFIBBBAnRqKAIAtyAOYhshGiAQQQFqIRAMA\
QsLIAQoAgAhGSAFKAIAIRgDQCAIIBxKBEAgCSAKaiAcbCALaiITIAlqIhBBAWsgAUEBa04EfyABBSAQC0EBayERIAYgHEECdGooAgAiEEEAIBBBAEobIhAgA\
kECayAQIAJBAWtIGyEVIAwEQCADIBxBB3RqIh4gDUECdGogFTYCAEEAIRIgDSEVQQAhHQNAIBsgHUoEQCAeIBVBAnRqKAIAIh8gEk4EQCACIB9rIRAgAiASa\
yEUIAQgHUECdGooAgAhICARIBMiEkgEfyARIRIgEwUgEQshFiAQIBRKBEAgECAUIRAhFAsgFiABQQFrIhdMBEAgFiEXCyAUIAJBAWsiFkwEQCAUIRYLAkAgF\
yASQQAgEkEAThsiEkggEEEAIBBBAE4bIhAgFkpyDQAgAUECdCEUIAAgASAQbCASakECdGohECAAIAEgFmwgEmpBAnRqIRYgFyASa0ECdCIXRQRAA0AgECAWT\
QRAIBAgIDYCACAQIBRqIRAMAQsLDAELA0AgECAWTQRAIBcgECISaiEhA0AgEiAhTQRAIBIgIDYCACASQQRqIRIMAQsLIBAgFGohEAwBCwsLIB9BAWohEgsgF\
UEBakEPcSEVIB1BAWohHQwBCwsgEkEBayEVBSAVQQBOBEACQCACIBVrIRAgESATIhJIBH8gESESIBMFIBELIRQgAiAQSAR/IBAgAiEQBSACCyEWIBQgAUEBa\
yIXTARAIBQhFwsgFiACQQFrIhRMBEAgFiEUCyAXIBJBACASQQBOGyISSCAQQQAgEEEAThsiECAUSnINACABQQJ0IRYgACABIBBsIBJqQQJ0aiEQIAAgASAUb\
CASakECdGohFCAXIBJrQQJ0IhdFBEADQCAQIBRNBEAgECAZNgIAIBAgFmohEAwBCwsMAQsDQCAQIBRNBEAgFyAQIhJqIR0DQCASIB1NBEAgEiAZNgIAIBJBB\
GohEgwBCwsgECAWaiEQDAELCwsLCwJAIA9FDQBBASAVIBVBAEwbIRdBfyAHIBxBAnRqKAIAIhAgAiAQTBshECAMRQRAIBAgF04EQAJAIAIgEGshFCARIBMiE\
EgEQCARIRAgEyERCyABQQFrIhIgEU4EQCARIRILIBQgAkEBayIRTARAIBQhEQsgFEEAIBRBAE4bIhQgEUogEEEAIBBBAE4bIhMgEkpyDQAgAUECdCEVIAAgA\
SAUbCATakECdGohECAAIAEgEWwgE2pBAnRqIRQgEiATa0ECdCISRQRAA0AgECAUTQRAIBAgGDYCACAQIBVqIRAMAQsLDAELA0AgECAUTQRAIBAhESAQIBJqI\
RMDQCARIBNNBEAgESAYNgIAIBFBBGohEQwBCwsgECAVaiEQDAELCwsLDAELIAMgHEEFdEEQakECdGoiHSANQQJ0aiAQNgIAQQ8hFQNAIBVBAE4EQCAdIA0gF\
WpBD3FBAnRqIhIoAgAiECACTgRAIBJBfzYCAEF/IRALIBogFXVBAXEgECAXTnEEQAJAIAIgEGsiHiEWIAUgFUECdGooAgAhHyABQQFrIhQgESATIhJIBH8gE\
SESIBMFIBELIhBOBEAgECEUCyACQQFrIhAgFkgEQCAQIRYLIBQgEkEAIBJBAE4bIhJIIB5BACAeQQBOGyIQIBZKcg0AIAFBAnQhHiAAIAEgEGwgEmpBAnRqI\
RAgACABIBZsIBJqQQJ0aiEWIBQgEmtBAnQiFEUEQANAIBAgFk0EQCAQIB82AgAgECAeaiEQDAELCwwBCwNAIBAgFk0EQCAUIBAiEmohIANAIBIgIE0EQCASI\
B82AgAgEkEEaiESDAELCyAQIB5qIRAMAQsLCwsgFUEBayEVDAELCwsgHEEBaiEcDAELCws=";
    }
  });

  // upstream/visualizers/src/bars-kernel.ts
  function newArena(n) {
    if (A.barsKernel === "js" || broken)
      return null;
    try {
      if (!M) {
        var bin = atob(BARS_WASM), bytes_1 = new Uint8Array(bin.length);
        for (var i = 0; i < bin.length; i++)
          bytes_1[i] = bin.charCodeAt(i);
        M = new WebAssembly.Module(bytes_1);
      }
      var k = new WebAssembly.Instance(M, {}).exports;
      var at_1 = k.heapBase(), s = n + 3 & ~3;
      var bytes = at_1 + 4 * (s + 32768 + 32 + 2048);
      var have = k.memory.buffer.byteLength;
      if (have < bytes)
        k.memory.grow(Math.ceil((bytes - have) / 65536));
      var buf_1 = k.memory.buffer;
      var i32 = function(o, len) {
        return new Int32Array(buf_1, at_1 + 4 * o, len);
      };
      var ar = {
        k: k,
        px: new Uint32Array(buf_1, at_1, n),
        history: i32(s, 32768),
        levelTrail: i32(s + 32768, 16),
        peakTrail: i32(s + 32784, 16),
        lv: i32(s + 32800, 1024),
        pk: i32(s + 33824, 1024)
      };
      RESIDENT.set(buf_1, ar);
      return ar;
    } catch (_a) {
      broken = true;
      return null;
    }
  }
  function arenaOf(a) {
    var mode = A.barsKernel;
    if (mode === "js")
      return null;
    var buf = a.buffer;
    var ar = buf && RESIDENT.get(buf) || null;
    if (!ar && mode === "wasm")
      throw new Error("Bars: the WebAssembly kernel is unavailable here");
    return ar;
  }
  var M, broken, RESIDENT;
  var init_bars_kernel = __esm({
    "upstream/visualizers/src/bars-kernel.ts": function() {
      init_ns();
      init_bars_wasm();
      A.barsKernel = "auto";
      M = null;
      broken = false;
      RESIDENT = /* @__PURE__ */ new WeakMap();
    }
  });

  // upstream/visualizers/src/bars.ts
  var bars_exports = {};
  __export(bars_exports, {
    Bars: function() {
      return Bars;
    },
    T_exp: function() {
      return T_exp;
    },
    T_lin: function() {
      return T_lin;
    },
    T_mant: function() {
      return T_mant;
    }
  });
  function fastLog32(x) {
    _f[0] = x;
    var b = _u[0];
    return T_mant[b >>> 12 & 2047] + T_exp[b >>> 23 & 255];
  }
  function legacyPreset(base, level, peak) {
    var p = Object.assign({}, PRESETS[base], { legacy: true });
    if (level !== void 0)
      p.levelColor = level;
    if (peak !== void 0)
      p.peakColor = peak;
    return p;
  }
  function fillRect(S7, x1, y1, x2, y2, c) {
    var t;
    if (x1 > x2) {
      t = x1;
      x1 = x2;
      x2 = t;
    }
    if (y1 > y2) {
      t = y1;
      y1 = y2;
      y2 = t;
    }
    if (x1 < 0)
      x1 = 0;
    if (y1 < 0)
      y1 = 0;
    if (x2 > S7.w - 1)
      x2 = S7.w - 1;
    if (y2 > S7.h - 1)
      y2 = S7.h - 1;
    var W5 = S7.w, px = S7.px, n = x2 - x1, o = y1 * W5 + x1, e = y2 * W5 + x1;
    if (n === 0) {
      for (; o <= e; o += W5)
        px[o] = c;
      return;
    }
    for (; o <= e; o += W5)
      for (var i = o, ie = o + n; i <= ie; i++)
        px[i] = c;
  }
  function line(S7, x0, y0, x1, y1, c) {
    var xL = x0, yL = y0, xR = x1, yR = y1;
    if (x0 > x1) {
      xL = x1;
      yL = y1;
      xR = x0;
      yR = y0;
    }
    if (xL < 0 || xR >= S7.w)
      return;
    if (yR < yL ? yR < 0 || yL >= S7.h : yL < 0 || yR >= S7.h)
      return;
    var W5 = S7.w, px = S7.px, dx = xR - xL, dy = Math.abs(yR - yL), sy = yR < yL ? -1 : 1;
    var x = xL, y = yL, e, t, k;
    px[y * W5 + x] = c;
    if (dy === 0) {
      while (x < xR)
        px[y * W5 + ++x] = c;
      return;
    }
    if (dx === 0) {
      while (y !== yR) {
        y += sy;
        px[y * W5 + x] = c;
      }
      return;
    }
    if (dx < dy) {
      for (e = -dy, k = 0; k < dy; k++) {
        t = 2 * dx + e;
        if (t < 1)
          e = t;
        else {
          x++;
          e = t - 2 * dy;
        }
        y += sy;
        px[y * W5 + x] = c;
      }
    } else {
      for (e = -dx, k = 0; k < dx; k++) {
        t = 2 * dy + e;
        if (t < 1)
          e = t;
        else {
          y += sy;
          e = t - 2 * dx;
        }
        x++;
        px[y * W5 + x] = c;
      }
    }
  }
  function stepToward(c, target, rate) {
    var o = 0;
    for (var sh = 16; sh >= 0; sh -= 8) {
      var v = c >> sh & 255, t = target >> sh & 255;
      v = v < t ? Math.min(t, v + rate) : Math.max(t, v - rate);
      o |= v << sh;
    }
    return o >>> 0;
  }
  var F32, HZ_PER_BIN, T_lin, T_mant, T_exp, _f, _u, PRESET_NAMES, PRESETS, pi, Bars;
  var init_bars = __esm({
    "upstream/visualizers/src/bars.ts": function() {
      init_ns();
      init_rand();
      init_effect();
      init_bars_kernel();
      F32 = Math.fround;
      HZ_PER_BIN = 21.513671875;
      T_lin = new Float32Array(256);
      T_mant = new Int32Array(2048);
      T_exp = new Int32Array(256);
      (function() {
        var K2 = 255 / 80 * 10 * Math.log10(2), i;
        for (i = 1; i < 256; i++)
          T_lin[i] = F32(+F32(Math.pow(10, 8 * i / 255)).toPrecision(7));
        for (i = 0; i < 2048; i++)
          T_mant[i] = Math.trunc(K2 * Math.log2(1 + i / 2048) + 0.5);
        for (i = 0; i < 256; i++)
          T_exp[i] = Math.trunc(K2 * (i - 127) + 0.5);
      })();
      _f = new Float32Array(1);
      _u = new Uint32Array(_f.buffer);
      PRESET_NAMES = [
        "Bars",
        "Ocean Mist",
        "Fire Storm",
        "Scope",
        "Bars (WMP 7-8)",
        "Ocean Mist (WMP 7-10)",
        "Fire Storm (WMP 7-10)",
        "Scope (WMP 7-8)",
        "Bars (WMP 9)",
        "Scope (WMP 9)",
        "Bars (WMP 10)",
        "Scope (WMP 10)"
      ];
      PRESETS = [
        {
          levelColor: 10808076,
          peakColor: 14674679,
          displayMode: 1,
          levelWidth: 5,
          levelFallbackSpeed: 4,
          peakHangTime: 4,
          fadeMode: 0,
          horizontalSpacing: 1,
          showPeaks: true
        },
        {
          levelColor: 255,
          peakColor: 16777215,
          displayMode: 2,
          levelWidth: 0,
          levelFallbackSpeed: 4,
          fadeMode: 4,
          fadeRate: 20,
          horizontalSpacing: 0,
          showPeaks: true
        },
        {
          levelColor: 16753920,
          peakColor: 16711680,
          displayMode: 2,
          levelWidth: 0,
          levelFallbackSpeed: 4,
          fadeMode: 1,
          fadeRate: 15,
          horizontalSpacing: 0,
          showPeaks: true
        },
        { levelColor: 10808076, peakColor: 14674679, displayMode: 3, fadeMode: 0, horizontalSpacing: 0, showPeaks: true }
      ];
      PRESETS.push(legacyPreset(0, 45088, 2105599), legacyPreset(1), legacyPreset(2), legacyPreset(3, 10551200, 16711680),
      legacyPreset(0, 9036054, 6320575), legacyPreset(3, 9036054, 6320575), legacyPreset(0, 10808076, 3566259), legacyPreset(
      3, 10808076, 3566259));
      for (pi = 0; pi < 4; pi++)
        PRESETS[pi].legacy = false;
      Bars = (function() {
        function Bars2(cfg) {
          cfg = cfg || {};
          this.options = Object.assign({ intended: false, fps: 60, backgroundColor: 0 }, cfg.options);
          this.displayMode = 1;
          this.showPeaks = true;
          this.peakHangTime = 0;
          this.peakFallbackAcceleration = 0.2;
          this.peakFallbackSpeed = 1;
          this.levelFallbackAcceleration = 0;
          this.levelFallbackSpeed = 5;
          this.levelColor = 65535;
          this.peakColor = 16711680;
          this.horizontalSpacing = 1;
          this.levelWidth = 0;
          this.levelScale = 1;
          this.fadeRate = 20;
          this.fadeMode = 0;
          this.channels = 2;
          this.bgColor = this.options.backgroundColor | 0;
          this.levelValue = new Int32Array(2048);
          this.levelSpeed = new Float32Array(2048);
          this.peakValue = new Int32Array(2048);
          this.peakSpeed = new Float32Array(2048);
          this.peakHang = new Int32Array(2048);
          this.history = new Int32Array(2048 * 16);
          this.bandEdge = new Float32Array(1025);
          this.buf0 = new Uint8Array(1024);
          this.buf1 = new Uint8Array(1024);
          this.levelTrail = new Int32Array(16);
          this.peakTrail = new Int32Array(16);
          this.lv = new Int32Array(1024);
          this.pk = new Int32Array(1024);
          this.lastTimeStamp = 0;
          this.skipUpdate = false;
          this.colourDirty = false;
          this.trailHead = 0;
          this.trailRows = 0;
          this.trailActive = 0;
          this.lastBarCount = 0;
          this.bandN = 0;
          this.legacy = false;
          this.bandLegacy = false;
          this.frame = 0;
          this.bars = 0;
          this.barW = 0;
          this.xoff = 0;
          this.preset = 0;
          this.setPreset(cfg.preset | 0);
          this.resize(cfg.width || 640, cfg.height || 480);
        }
        Bars2.prototype.seed = function(n) {
          A.srand(n | 0);
          return this;
        };
        Bars2.prototype.setPreset = function(n) {
          n = n | 0;
          if (n < 0 || n >= PRESETS.length)
            return false;
          var p = PRESETS[n];
          this.preset = n;
          this.bgColor = 0;
          for (var k in p)
            this[k] = p[k];
          this.levelValue.fill(0);
          this.levelSpeed.fill(0);
          this.peakValue.fill(0);
          this.peakSpeed.fill(0);
          this.peakHang.fill(0);
          this.resetHistory();
          this.rebuildTrailPalette();
          return true;
        };
        Bars2.prototype.resetHistory = function() {
          this.history.fill(-1);
          this.trailRows = 0;
          this.trailActive = 0;
        };
        Bars2.prototype.rebuildTrailPalette = function() {
          var lc = this.levelColor >>> 0, pc = this.peakColor >>> 0, bg = this.bgColor >>> 0;
          for (var k = 0; k < 16; k++) {
            this.levelTrail[k] = lc;
            this.peakTrail[k] = pc;
            lc = stepToward(lc, bg, this.fadeRate);
            pc = stepToward(pc, bg, this.fadeRate);
          }
          this.terminator = bg;
        };
        Bars2.prototype.resize = function(w, h) {
          this.w = Math.max(1, w | 0);
          this.h = Math.max(1, h | 0);
          var ar = newArena(this.w * this.h);
          if (ar) {
            this.surface = { w: this.w, h: this.h, px: ar.px.fill(this.bgColor) };
            this.history = ar.history;
            this.levelTrail = ar.levelTrail;
            this.peakTrail = ar.peakTrail;
            this.lv = ar.lv;
            this.pk = ar.pk;
          } else
            this.surface = A.makeSurface(this.w, this.h, this.bgColor);
          this.resetHistory();
          this.rebuildTrailPalette();
        };
        Bars2.prototype.buildBandEdges = function(n) {
          var r, e = 20, i;
          if (this.legacy) {
            r = Math.exp(Math.log(1102.5) / n);
            for (i = 0; i <= n && i < this.bandEdge.length; i++) {
              this.bandEdge[i] = e;
              e = e * r;
            }
          } else {
            r = F32(Math.exp(Math.log(1102.5) / n));
            for (i = 0; i <= n && i < this.bandEdge.length; i++) {
              this.bandEdge[i] = e;
              e = F32(e * r);
            }
          }
          this.bandN = n;
          this.bandLegacy = this.legacy;
        };
        Bars2.prototype.reduceSpectrum = function(freq, out, nBars) {
          if (this.legacy) {
            this.reduceSpectrumX87(freq, out, nBars);
            return;
          }
          var frac = 1, bin = 0, cur = T_lin[freq[0]], edge = this.bandEdge;
          for (var i = 0; i < nBars; i++) {
            if (bin > 1023)
              return;
            var acc = 0, need = F32(F32(edge[i + 1] - edge[i]) / HZ_PER_BIN);
            while (need > 0) {
              var take = frac < need ? frac : need;
              frac = F32(frac - take);
              need = F32(need - take);
              acc = F32(acc + F32(take * cur));
              if (frac <= 0) {
                bin++;
                if (bin > 1023)
                  break;
                frac = 1;
                cur = T_lin[freq[bin]];
              }
            }
            var v = fastLog32(acc);
            out[i] = v >= 256 ? 255 : v < 0 ? 0 : v;
          }
        };
        Bars2.prototype.reduceSpectrumX87 = function(freq, out, nBars) {
          var frac = 1, bin = 0, cur = T_lin[freq[0]], edge = this.bandEdge;
          for (var i = 0; i < nBars; i++) {
            if (bin > 1023)
              return;
            var acc = 0, need = (edge[i + 1] - edge[i]) / HZ_PER_BIN;
            while (need > 0) {
              var take = need <= frac ? need : frac;
              acc = F32(take * cur + acc);
              var needF = F32(need - take);
              need = need - take;
              frac = frac - take;
              if (frac <= 0) {
                bin++;
                if (bin > 1023)
                  break;
                cur = T_lin[freq[bin]];
                frac = 1;
                need = needF;
              }
            }
            var v = fastLog32(acc);
            out[i] = v >= 256 ? 255 : v < 0 ? 0 : v;
          }
        };
        Bars2.prototype.levelFall = function(newValue, i) {
          var cur = this.levelValue[i];
          if (this.skipUpdate)
            return cur;
          if (newValue > cur) {
            this.levelValue[i] = newValue;
            this.levelSpeed[i] = this.levelFallbackSpeed;
            return newValue;
          }
          var s = this.levelSpeed[i];
          this.levelValue[i] = cur - (s | 0);
          this.levelSpeed[i] = F32(s + this.levelFallbackAcceleration);
          return cur < 0 ? 0 : cur;
        };
        Bars2.prototype.peakUpdate = function(level, i) {
          var cur = this.peakValue[i];
          if (this.skipUpdate)
            return cur;
          if (cur < level) {
            this.peakValue[i] = level;
            if (level >= 1) {
              this.peakSpeed[i] = this.peakFallbackSpeed;
              this.peakHang[i] = 0;
            } else
              this.peakSpeed[i] = 0;
            return level;
          }
          if (this.peakHang[i] > this.peakHangTime) {
            var s = this.peakSpeed[i];
            this.peakValue[i] = cur - (s | 0);
            this.peakSpeed[i] = F32(s + this.peakFallbackAcceleration);
            return cur < 0 ? 0 : cur;
          }
          this.peakHang[i]++;
          return cur;
        };
        Bars2.prototype.fadeStep = function() {
          var S7 = this.surface;
          if (this.colourDirty) {
            this.resetHistory();
            this.rebuildTrailPalette();
            S7.px.fill(this.bgColor);
            this.colourDirty = false;
            return;
          }
          if (this.h > 1 && this.fadeRate !== 255 && this.fadeMode !== 0) {
            if (this.fadeMode >= 5)
              return;
            var shift = this.fadeMode === 4 ? 0 : 1;
            if (shift) {
              var n = this.trailRows * 16, H = this.h, ar = arenaOf(this.history);
              if (ar)
                ar.k.sink(this.history.byteOffset, n, H);
              else
                for (var k = 0; k < n; k++) {
                  var v = this.history[k];
                  if (v >= 0 && v < H)
                    this.history[k] = v - shift;
                }
            }
            this.trailActive = 1;
            this.trailHead = this.trailHead - 1 & 15;
            S7.px.fill(this.bgColor);
          } else {
            S7.px.fill(this.bgColor);
          }
        };
        Bars2.prototype.drawLevelBar = function(row, x, x2, level) {
          var S7 = this.surface, H = this.h;
          var h = level > 0 ? level : 0;
          var top = h < H - 1 ? h : H - 2;
          if (!this.trailActive) {
            if (top >= 0)
              fillRect(S7, x, H - top, x2, H, this.levelTrail[0]);
            return top;
          }
          var base = row * 16;
          this.history[base + this.trailHead] = top;
          var drawnTo = 0, pos = this.trailHead;
          for (var k = 0; k < 16; k++) {
            if (this.levelTrail[k] === this.terminator)
              break;
            var v = this.history[base + pos];
            if (v >= drawnTo) {
              fillRect(S7, x, H - v, x2, H - drawnTo, this.levelTrail[k]);
              drawnTo = v + 1;
            }
            pos = pos + 1 & 15;
            if (pos === this.trailHead)
              break;
          }
          return drawnTo - 1;
        };
        Bars2.prototype.drawPeakCap = function(row, x, x2, peak, drawn) {
          var S7 = this.surface, H = this.h;
          var floor2 = drawn > 0 ? drawn : 1;
          var v = peak < H ? peak : -1;
          if (!this.trailActive) {
            if (v >= floor2)
              fillRect(S7, x, H - v, x2, H - v, this.peakTrail[0]);
            return;
          }
          var base = row * 16;
          this.history[base + this.trailHead] = v;
          for (var k = 15; k >= 0; k--) {
            var pos = this.trailHead + k & 15;
            var hv = this.history[base + pos];
            if (hv >= H) {
              this.history[base + pos] = -1;
              hv = -1;
            }
            if (this.peakTrail[k] !== this.terminator && hv >= floor2)
              fillRect(S7, x, H - hv, x2, H - hv, this.peakTrail[k]);
          }
        };
        Bars2.prototype.drawBars = function(L, nBars) {
          var W5 = this.w, H = this.h, spacing = this.horizontalSpacing;
          var barW = this.levelWidth;
          if (barW === 0) {
            barW = (W5 - (nBars - 1) * spacing) / nBars | 0;
            if (barW < 1)
              barW = 1;
          }
          var n = (W5 / (barW + spacing) | 0) + 1;
          if (n > nBars)
            n = nBars;
          var xoff = Math.max(0, W5 - (barW + spacing) * n) / 2 | 0;
          if (this.lastBarCount !== nBars || this.bandLegacy !== this.legacy || this.options.intended && this.bandN !== n) {
            this.buildBandEdges(n);
            this.lastBarCount = nBars;
          }
          var nUse = n < 1024 ? n : 1024;
          this.bars = nUse;
          this.barW = barW;
          this.xoff = xoff;
          this.reduceSpectrum(L.freq[0], this.buf0, nUse);
          if (this.channels > 1)
            this.reduceSpectrum(L.freq[1], this.buf1, nUse);
          this.trailRows = nUse * 2;
          var playing = L.state === 2, scale = this.levelScale, lv = this.lv, pk = this.pk, peaks = this.showPeaks;
          for (var i = 0; i < nUse; i++) {
            var h0 = F32(F32(F32(this.buf0[i] * H) / 255) * scale) | 0;
            if (h0 > 0 && playing)
              h0 += (A.rand() * 20 / 32767 | 0) - 10;
            var h = h0;
            if (this.channels > 1) {
              var h1 = F32(F32(F32(this.buf1[i] * H) / 255) * scale) | 0;
              if (h1 > 0 && playing)
                h1 += (A.rand() * 20 / 32767 | 0) - 10;
              h = h0 > h1 ? h0 : h1;
            }
            lv[i] = this.levelFall(h, i);
            if (peaks)
              pk[i] = this.peakUpdate(lv[i], i);
          }
          var ar = arenaOf(this.surface.px);
          if (ar) {
            ar.k.draw(ar.px.byteOffset, W5, H, ar.history.byteOffset, ar.levelTrail.byteOffset, ar.peakTrail.byteOffset,
            ar.lv.byteOffset, ar.pk.byteOffset, nUse, barW, spacing, xoff, this.trailActive, this.trailHead, this.terminator,
            peaks ? 1 : 0);
            return;
          }
          for (i = 0; i < nUse; i++) {
            var x = (barW + spacing) * i + xoff;
            var x2 = x + barW;
            if (x2 - 1 >= W5 - 1)
              x2 = W5;
            x2--;
            var drawn = this.drawLevelBar(2 * i, x, x2, lv[i]);
            if (peaks)
              this.drawPeakCap(2 * i + 1, x, x2, pk[i], drawn);
          }
        };
        Bars2.prototype.drawScope = function(L) {
          var S7 = this.surface, W5 = this.w, H = this.h, wave = L.wave[0];
          var m = W5 < H ? W5 : H;
          var yc = (H >> 1) - (m >> 2);
          var amp = F32((m >> 1) * 390625e-8);
          var yPrev = (F32(wave[0] * amp) | 0) + yc, c = this.levelTrail[0], x, y;
          if (W5 <= 1024) {
            var acc = 0;
            var step = F32(F32(1024 / W5) * 9765625e-10), sum, idx;
            for (x = 1; x < W5; x++) {
              if (this.legacy) {
                sum = acc + step;
                idx = Math.trunc(sum * 1024);
                acc = F32(sum);
                y = (F32((idx < 1024 ? wave[idx] : L.wave[1][idx - 1024]) * amp) | 0) + yc;
              } else {
                acc = F32(acc + step);
                idx = F32(acc * 1024) | 0;
                if (idx > 1023)
                  idx = 1023;
                y = (F32(wave[idx] * amp) | 0) + yc;
              }
              line(S7, x - 1, yPrev, x, y, c);
              yPrev = y;
            }
          } else {
            var xPrev = 0;
            for (var i = 1; i < 1024; i++) {
              x = F32(F32(i * 9765625e-10) * W5) | 0;
              y = (F32(wave[i] * amp) | 0) + yc;
              line(S7, xPrev, yPrev, x, y, c);
              xPrev = x;
              yPrev = y;
            }
          }
        };
        Bars2.prototype.drawDots = function(L) {
          var S7 = this.surface, H = this.h, wave = L.wave[0];
          var n = this.w < 1024 ? this.w : 1024, c = this.levelTrail[0];
          for (var i = 1; i < n; i++) {
            var y = (H / 2 | 0) - (F32(F32((wave[i] - 128) * -78125e-7) * (H - 1)) | 0);
            if (y < 0)
              y = 0;
            else if (y > H - 1)
              y = H - 1;
            S7.px[y * S7.w + i] = c;
          }
        };
        Bars2.prototype.render = function(L) {
          var S7 = this.surface;
          if (!L)
            return S7;
          var bg = this.options.backgroundColor | 0;
          if (bg !== this.bgColor) {
            this.bgColor = bg;
            this.colourDirty = true;
          }
          if (L.state === 0) {
            S7.px.fill(this.bgColor);
            return S7;
          }
          this.skipUpdate = L.state === 1 || L.timeStamp === this.lastTimeStamp;
          this.frame++;
          if (!this.skipUpdate) {
            this.fadeStep();
            if (this.displayMode === 3)
              this.drawScope(L);
            else if (this.displayMode === 4)
              this.drawDots(L);
            else
              this.drawBars(L, this.displayMode === 0 ? 20 : this.displayMode === 1 ? 50 : 1024);
            this.lastTimeStamp = L.timeStamp;
          }
          return S7;
        };
        Bars2.prototype.debug = function() {
          return {
            engine: "Bars and Waves",
            preset: this.preset,
            presetName: PRESET_NAMES[this.preset],
            displayMode: this.displayMode,
            size: this.w + "x" + this.h,
            bars: this.bars,
            barWidth: this.barW,
            spacing: this.horizontalSpacing,
            xoff: this.xoff,
            levelColor: "#" + ("000000" + this.levelColor.toString(16)).slice(-6),
            peakColor: "#" + ("000000" + this.peakColor.toString(16)).slice(-6),
            fadeMode: this.fadeMode,
            fadeRate: this.fadeRate,
            trail: this.trailActive ? "on head " + this.trailHead : "off",
            levelFallbackSpeed: this.levelFallbackSpeed,
            peakHangTime: this.peakHangTime,
            frame: this.frame,
            skipUpdate: this.skipUpdate,
            level0: this.levelValue[0],
            peak0: this.peakValue[0]
          };
        };
        Bars2.PRESET_NAMES = PRESET_NAMES;
        return Bars2;
      })();
      A.Bars = Bars;
    }
  });

  // upstream/visualizers/src/spikes/index.ts
  var spikes_exports = {};
  __export(spikes_exports, {
    Spikes: function() {
      return Spikes;
    }
  });
  function px32(colorref) {
    return (colorref & 255) << 16 | colorref & 65280 | colorref >>> 16 & 255;
  }
  function line2(S7, x0, y0, x1, y1, c) {
    var W5 = S7.w, H = S7.h, px = S7.px;
    if (x1 >= W5)
      x1 = W5 - 1;
    if (x1 < 0)
      x1 = 0;
    if (y1 >= H)
      y1 = H - 1;
    if (y1 < 0)
      y1 = 0;
    var dx = x1 - x0, dy = y1 - y0;
    var adx = dx < 0 ? -dx : dx, ady = dy < 0 ? -dy : dy;
    var sx = dx < 0 ? -1 : dx > 0 ? 1 : 0, sy = dy < 0 ? -1 : dy > 0 ? 1 : 0;
    var x = x0, y = y0, e, k;
    px[y * W5 + x] = c;
    if (adx >= ady) {
      for (e = ady >> 1, k = adx; k > 0; k--) {
        e += ady;
        if (e >= adx) {
          e -= adx;
          y += sy;
        }
        x += sx;
        px[y * W5 + x] = c;
      }
    } else {
      for (e = adx >> 1, k = ady; k > 0; k--) {
        e += adx;
        if (e >= ady) {
          e -= ady;
          x += sx;
        }
        y += sy;
        px[y * W5 + x] = c;
      }
    }
  }
  var PRESET_NAMES2, PRESETS2, COS, SIN, Spikes;
  var init_spikes = __esm({
    "upstream/visualizers/src/spikes/index.ts": function() {
      init_ns();
      PRESET_NAMES2 = ["Spike", "Amoeba"];
      PRESETS2 = [
        { displayMode: 0, fallbackSpeed: 3, foregroundColor: 1 },
        { displayMode: 1, fallbackSpeed: 2, foregroundColor: 1113872 }
      ];
      COS = new Float64Array(256);
      SIN = new Float64Array(256);
      (function() {
        for (var i = 0, a = 0; i < 256; i++, a += 0.012271846303085117) {
          COS[i] = Math.cos(a);
          SIN[i] = Math.sin(a);
        }
      })();
      Spikes = (function() {
        function Spikes2(cfg) {
          var _a;
          this.preset = 0;
          this.displayMode = 0;
          this.fallbackSpeed = 3;
          this.foregroundColor = 16;
          this.level = new Float32Array(2048).fill(64);
          this.lastTimeStamp = 0;
          this.hold = false;
          this.frame = 0;
          this.w = 1;
          this.h = 1;
          cfg = cfg || {};
          this.options = Object.assign({ intended: false, fps: 60, backgroundColor: 0 }, cfg.options);
          this.channels = (_a = cfg.channels) !== null && _a !== void 0 ? _a : 2;
          this.surface = { w: 1, h: 1, px: new Uint32Array(1) };
          this.setPreset(cfg.preset | 0);
          this.resize(cfg.width || 640, cfg.height || 480);
        }
        Spikes2.prototype.seed = function(n) {
          return this;
        };
        Spikes2.prototype.setPreset = function(n) {
          n = n | 0;
          if (n < 0 || n >= PRESETS2.length)
            return false;
          var p = PRESETS2[n];
          this.preset = n;
          this.displayMode = p.displayMode;
          this.fallbackSpeed = p.fallbackSpeed;
          this.foregroundColor = p.foregroundColor;
          var fg = this.options.foregroundColor;
          if (fg != null)
            this.foregroundColor = (fg & 255) << 16 | fg & 65280 | fg >>> 16 & 255;
          return true;
        };
        Spikes2.prototype.mediaInfo = function(channels) {
          this.channels = channels | 0;
        };
        Spikes2.prototype.resize = function(w, h) {
          this.w = Math.max(1, w | 0);
          this.h = Math.max(1, h | 0);
          this.surface = { w: this.w, h: this.h, px: new Uint32Array(this.w * this.h) };
        };
        Spikes2.prototype.value = function(wave, ch, i) {
          var k = ch * 1024 + i, held = this.level[k];
          if (this.hold)
            return held | 0;
          var v = wave[i] >> 1;
          if (v > held) {
            this.level[k] = v;
            return v;
          }
          this.level[k] = Math.fround(held - this.fallbackSpeed);
          var r = held | 0;
          return r < 64 ? 64 : r;
        };
        Spikes2.prototype.color = function(v) {
          var fg = this.foregroundColor, r = fg & 255, g = fg >> 8 & 255, b = fg >> 16 & 255;
          r = r ? r + 4 * v - 180 : 0;
          g = g ? g + 4 * v - 180 : 0;
          b = b ? b + 4 * v - 180 : 0;
          if (r >= 255)
            r = 255;
          if (g >= 255)
            g = 255;
          if (b >= 255)
            b = 255;
          return (r & 255) << 16 | (g & 255) << 8 | b & 255;
        };
        Spikes2.prototype.dot = function(x, y, c) {
          var S7 = this.surface;
          if (x >= 0 && x < S7.w && y >= 0 && y < S7.h)
            S7.px[y * S7.w + x] = c;
        };
        Spikes2.prototype.render = function(L) {
          var S7 = this.surface;
          if (!L)
            return S7;
          var bg = this.options.backgroundColor & 16777215;
          if (L.state === 0) {
            S7.px.fill(bg);
            return S7;
          }
          this.hold = L.state === 1 || L.timeStamp === this.lastTimeStamp;
          this.frame++;
          var W5 = this.w, H = this.h, m = W5 < H ? W5 : H;
          var cx = W5 >> 1, cy = H >> 1, dots = this.displayMode !== 0, i, v, c, rad, x, t;
          S7.px.fill(bg);
          if (this.channels > 1) {
            for (i = 0; i < 256; i++) {
              v = this.value(L.wave[0], 0, i);
              c = this.color(v);
              rad = m * v >> 8;
              x = cx + (COS[i] * rad | 0);
              t = SIN[i] * rad | 0;
              if (dots)
                this.dot(x, cy - t, c);
              else
                line2(S7, cx, cy, x, cy - t, c);
              v = this.value(L.wave[1], 1, i);
              c = this.color(v);
              rad = m * v >> 8;
              x = cx + (COS[i] * rad | 0);
              t = SIN[i] * rad | 0;
              if (dots)
                this.dot(x, cy + t, c);
              else
                line2(S7, cx, cy, x, cy + t, c);
            }
          } else {
            for (i = 0; i < 256; i++) {
              v = this.value(L.wave[0], 0, i);
              c = this.color(v);
              rad = m * v >> 8;
              x = cx + (COS[i] * rad | 0);
              t = SIN[i] * rad | 0;
              if (dots) {
                this.dot(x, cy - t, c);
                this.dot(x, cy + t, c);
              } else {
                line2(S7, cx, cy, x, cy - t, c);
                line2(S7, cx, cy, x, cy + t, c);
              }
            }
          }
          this.lastTimeStamp = L.timeStamp;
          return S7;
        };
        Spikes2.prototype.debug = function() {
          return {
            engine: "Spikes",
            preset: this.preset,
            presetName: PRESET_NAMES2[this.preset],
            size: this.w + "x" + this.h,
            channels: this.channels,
            displayMode: this.displayMode,
            fallbackSpeed: this.fallbackSpeed,
            foregroundColor: "#" + ("000000" + px32(this.foregroundColor).toString(16)).slice(-6),
            frame: this.frame,
            hold: this.hold,
            level0: this.level[0],
            level1: this.level[1024]
          };
        };
        Spikes2.PRESET_NAMES = PRESET_NAMES2;
        return Spikes2;
      })();
      A.Spikes = Spikes;
    }
  });

  // upstream/visualizers/src/ambience/maps.ts
  function norm(h, l) {
    var s = h + l;
    return [s, l - (s - h)];
  }
  function add(x, y) {
    var s = x[0] + y[0], b = s - x[0], e = x[0] - (s - b) + (y[0] - b);
    return norm(s, e + x[1] + y[1]);
  }
  function mul(x, y) {
    var p = x[0] * y[0];
    return norm(p, A.fma(x[0], y[0], -p) + x[0] * y[1] + x[1] * y[0]);
  }
  function mulD(x, d) {
    var p = x[0] * d;
    return norm(p, A.fma(x[0], d, -p) + x[1] * d);
  }
  function divD(x, d) {
    var q = x[0] / d, r = add(x, [-q * d, -A.fma(q, d, -q * d)]);
    return norm(q, r[0] / d);
  }
  function ddSinCos(a, wantSin) {
    var k = Math.round(a / PIO2[0]), q = k + (wantSin ? 3 : 0) & 3;
    var x = add(add([a, 0], mulD(PIO2, -k)), [-k * PIO2_3, 0]), x2 = mul(x, x);
    var odd = (q & 1) === 1;
    var t = odd ? x : [1, 0], sum = t;
    for (var j = 1; j < 16 && Math.abs(t[0]) > 1e-34; j++) {
      t = divD(mul(t, x2), odd ? -(2 * j) * (2 * j + 1) : -(2 * j - 1) * (2 * j));
      sum = add(sum, t);
    }
    return q === 1 || q === 2 ? [-sum[0], -sum[1]] : sum;
  }
  function trigTrunc(isSin, a, r) {
    var v = (isSin ? sin(a) : cos(a)) * r, n = Math.round(v);
    if (Math.abs(v - n) > 8 * Number.EPSILON * Math.abs(v))
      return v | 0;
    return mulD(ddSinCos(a, isSin), r)[0] | 0;
  }
  function finish(m, w, h, stride, x, y, cx, cy, a, r) {
    var sy = h - trigTrunc(true, a, r) - cy, sx = w - trigTrunc(false, a, r) - cx;
    m[w * y + x] = sx < 0 || sx >= w || sy < 0 || sy >= h ? x + y * stride : sy * stride + sx;
  }
  function swirlMap(w, h, stride, rot, sub) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var a = atan2(dy, dx) + rot, r = sqrt(dy * dy + dx * dx) - sub;
        if (r > 0)
          finish(m, w, h, stride, x, y, cx, cy, a, r);
        else
          m[w * y + x] = x + y * stride;
      }
    }
    return m;
  }
  function zoomMap(w, h, stride, rot, amt) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    var R4 = sqrt(w * w + h * h) * 0.5;
    for (var x = 0; x < w; x++) {
      var inv = 1 / R4;
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var r = sqrt(dy * dy + dx * dx), a = atan2(dy, dx) + rot;
        var k = amt < 0 ? (R4 - r) * inv : inv * r;
        var r2 = r - k * amt;
        if (r2 > 0)
          finish(m, w, h, stride, x, y, cx, cy, a, r2);
        else
          m[w * y + x] = x + y * stride;
      }
    }
    return m;
  }
  function falloffMap(w, h, stride, rot, amt) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    var R4 = sqrt(w * w + h * h) * 0.5;
    for (var x = 0; x < w; x++) {
      var inv = 1 / R4;
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var a0 = atan2(dy, dx), r = sqrt(dy * dy + dx * dx);
        var q = dx / cx;
        if (q < 0)
          q = -q;
        var v = q * rot;
        if (dx >= 0 !== dy >= 0)
          v = -v;
        var a = v + a0;
        var k = amt < 0 ? (R4 - r) * inv : inv * r;
        finish(m, w, h, stride, x, y, cx, cy, a, r - k * amt);
      }
    }
    return m;
  }
  function rippleMap(w, h, stride, rot, P3) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    for (var x = 0; x < w; x++) {
      var inv = 1 / P3;
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var r = sqrt(dy * dy + dx * dx), a = atan2(dy, dx) + rot;
        var rv = r, acc = 0, n = 200;
        while (rv > P3) {
          n--;
          rv -= P3;
          acc += P3;
          if (n < 0)
            break;
        }
        var t = (P3 - rv) * inv;
        var r2 = r - t * t * t * P3;
        finish(m, w, h, stride, x, y, cx, cy, a, r2 > acc ? r2 : acc);
      }
    }
    return m;
  }
  function bubbleMap(w, h, stride, rot) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    if (cy <= 10)
      return m;
    var R0 = cy - 10;
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var r = sqrt(dy * dy + dx * dx), a = atan2(dy, dx) + rot;
        if (r <= R0) {
          var q = r / R0;
          var k = q * q * q * R0;
          if (k < 1)
            k = 1;
          var r2 = r - k;
          if (!(r2 > 0))
            r2 = 0;
          finish(m, w, h, stride, x, y, cx, cy, a, r2);
        } else
          m[w * y + x] = x + y * stride;
      }
    }
    return m;
  }
  function dizzyMap(w, h, stride, rot) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var a0 = atan2(dy, dx), r = sqrt(dy * dy + dx * dx);
        var k = 1 - (dx < 0 ? -dx : dx) / cx;
        if (k < 0.05)
          k = F(0.05);
        var a = rot * k + a0;
        var r2 = r + (1 - k) * r * k * k * k * k * k;
        finish(m, w, h, stride, x, y, cx, cy, a, r2);
      }
    }
    return m;
  }
  function niagaraMap(w, h, stride, A2, B) {
    var m = new Int32Array(w * h), cx = w >> 1;
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var ax = cx - x < 0 ? x - cx : cx - x;
        var q = (cx - ax) / cx;
        var t1 = q * q * q * A2 | 0;
        var t2 = (1 - q) * B | 0;
        if (x > cx)
          t2 = -t2;
        var sx = x - t2, sy = y + t1;
        if (sx < 0)
          sx = 0;
        else if (sx >= w)
          sx = w - 1;
        if (sy < 0)
          sy = 0;
        else if (sy >= h)
          sy = h - 1;
        m[w * y + x] = sy * stride + sx;
      }
    }
    return m;
  }
  function blenderMap(w, h, stride, rot, sub, N2) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    var half = N2 >> 1;
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var r = sqrt(dy * dy + dx * dx) - sub;
        var a = atan2(dy, dx) + rot;
        var ri = r | 0, qd = ri / N2 | 0;
        var b = ri - qd * N2;
        if (b > half)
          b = N2 - b;
        var t = b / half, v = t * t * rot;
        a = qd % 2 === 0 ? a + v : a - v;
        if (r > 0)
          finish(m, w, h, stride, x, y, cx, cy, a, r);
        else
          m[w * y + x] = x + y * stride;
      }
    }
    return m;
  }
  function thingusMap(w, h, stride, rot, amt) {
    var m = new Int32Array(w * h), cx = w >> 1, cy = h >> 1;
    var A2 = w >> 2, B = (w >> 1) + (w >> 2);
    for (var x = 0; x < w; x++) {
      for (var y = 0; y < h; y++) {
        var dx = cx - x, dy = cy - y;
        var r = sqrt(dy * dy + dx * dx);
        var k = (A2 - r) / B;
        var r2 = amt * k + r;
        var a = atan2(dy, dx) + rot * k;
        if (r2 > 0)
          finish(m, w, h, stride, x, y, cx, cy, a, r2);
        else
          m[w * y + x] = x + y * stride;
      }
    }
    return m;
  }
  var F, sin, cos, atan2, sqrt, PIO2, PIO2_3;
  var init_maps = __esm({
    "upstream/visualizers/src/ambience/maps.ts": function() {
      init_ns();
      init_rand();
      F = Math.fround;
      sin = Math.sin;
      cos = Math.cos;
      atan2 = Math.atan2;
      sqrt = Math.sqrt;
      PIO2 = [1.5707963267948966, 6123233995736766e-32];
      PIO2_3 = -14973849048591698e-49;
    }
  });

  // upstream/visualizers/src/ambience/index.ts
  var ambience_exports = {};
  __export(ambience_exports, {
    Ambience: function() {
      return Ambience;
    },
    PALS: function() {
      return PALS;
    }
  });
  function lerpColor(a, b, t) {
    var o = 0;
    for (var s = 16; s >= 0; s -= 8) {
      var ca = a >>> s & 255, d = ((b >>> s & 255) - ca) * t | 0;
      o |= (ca + d & 255) << s;
    }
    return o;
  }
  var F2, sin2, cos2, F256, F255, K127, PI_F, HALF_PI_F, QUARTER_PI_BITS, PRESET_NAMES3, VARIANTS, RESOLUTIONS, HUES, PALS,
  Ambience;
  var init_ambience = __esm({
    "upstream/visualizers/src/ambience/index.ts": function() {
      init_ns();
      init_rand();
      init_maps();
      F2 = Math.fround;
      sin2 = Math.sin;
      cos2 = Math.cos;
      F256 = 390625e-8;
      F255 = F2(1 / 255);
      K127 = F2(1 / 127);
      PI_F = F2(3.14159);
      HALF_PI_F = F2(1.570795);
      QUARTER_PI_BITS = new Float32Array(new Uint32Array([1061752784]).buffer)[0];
      PRESET_NAMES3 = [
        "Random",
        "Swirl",
        "Warp",
        "Anon",
        "Falloff",
        "Water",
        "Bubble",
        "Dizzy",
        "Windmill",
        "Niagara",
        "Blender",
        "X Marks the Spot",
        "Down the Drain",
        "Thingus",
        "Random (WMP 7)",
        "Random (WMP 8)",
        "Random (WMP 9)",
        "Swirl (WMP 7-9)",
        "Warp (WMP 7-9)",
        "Anon (WMP 7-9)",
        "Water (WMP 7-9)",
        "Bubble (WMP 7-9)",
        "Dizzy (WMP 7-9)",
        "Niagara (WMP 7-8)"
      ];
      VARIANTS = PRESET_NAMES3.map(function(_, i) {
        return i < 14 ? [i, false, false, 13] : i === 14 ? [0, true, true, 12] : i === 15 ? [0, true, true, 13] : i === 16 ?
        [0, true, false, 13] : i === 23 ? [9, false, true, 13] : [[1, 2, 3, 5, 6, 7][i - 17], true, false, 13];
      });
      RESOLUTIONS = [[256, 192], [384, 288], [512, 384]];
      HUES = [
        [16711680, 16748656],
        [65280, 7405456],
        [255, 7377151],
        [16711935, 16740607],
        [16776960, 16777072],
        [65535, 7405567],
        [16777215, 16777215]
      ];
      PALS = new Uint32Array(104);
      HUES.forEach(function(_a, i) {
        var m = _a[0], light = _a[1];
        var j = i < 3 ? 2 - i : i, dark = m & 6316128;
        PALS.set([dark, light, dark, 16777215], i * 4);
        PALS.set([dark, j === 6 ? 10526880 : light, j === 6 ? 10526880 : light, 16777215], (13 + j) * 4);
        if (j < 6) {
          PALS.set([0, m, 0, 16777215], (7 + j) * 4);
          PALS.set([0, m, m, 16777215], (20 + j) * 4);
        }
      });
      Ambience = (function() {
        function Ambience2(cfg) {
          this.preset = 0;
          this.base = 0;
          this.v9 = false;
          this.oldNiagara = false;
          this.rndN = 13;
          this.w = 0;
          this.h = 0;
          this.cx = 0;
          this.cy = 0;
          this.pending = true;
          this.pal = new Uint8Array(1024);
          this.pal32 = new Uint32Array(256);
          this.lerp = new Uint32Array(4);
          this.snap = new Uint32Array(4);
          this.fadeT = 0;
          this.fadeStep = 0;
          this.fading = false;
          this.palCountdown = 200;
          this.palBase = 0;
          this.lut = new Uint8Array(256);
          this.lut2 = new Uint8Array(256);
          this.fade = new Uint8Array(1280);
          this.peak0 = 255;
          this.peak1 = 255;
          this.hist = new Int32Array(80);
          this.histPos = 0;
          this.stopCount = 300;
          this.maps = {};
          this.mapKey = "";
          this.rndCount = 0;
          this.rndLimit = 0;
          this.rndSub = 1;
          this.anonFlag = 1;
          this.waterFlag = 1;
          this.bubbleFlag = 1;
          this.dizzyFlag = 1;
          this.blendFlag = 1;
          this.xFlag = 1;
          this.drainFlag = 1;
          this.windAngle = 0;
          this.xAngle = 0;
          this.thingAngle = 0;
          this.niaMode = 0;
          this.niaPos = 0;
          this.niaFlag = 1;
          this.drainK = 0.75;
          this.drainAngle = 0;
          this.drainGrid = 0;
          this.frame = 0;
          this.last = null;
          this.out = new Uint32Array(0);
          cfg = cfg || {};
          this.options = Object.assign({ intended: false, fps: 60, backgroundColor: 0 }, cfg.options);
          this.channels = cfg.channels === void 0 ? 2 : cfg.channels | 0;
          this.target = this.from = PALS.subarray(0, 4);
          this.buildPalette(this.target);
          this.decayLut(1, 254, 1);
          this.fadeLut(false);
          this.setSize(cfg.width || RESOLUTIONS[0][0], cfg.height || RESOLUTIONS[0][1]);
          this.setPreset(cfg.preset ? cfg.preset | 0 : 0);
        }
        Ambience2.prototype.seed = function(n) {
          A.srand(n | 0);
          return this;
        };
        Ambience2.prototype.setSize = function(w, h) {
          this.w = Math.max(16, w | 0);
          this.h = Math.max(16, h | 0);
          this.cx = this.w >> 1;
          this.cy = this.h >> 1;
          this.out = new Uint32Array(this.w * this.h);
        };
        Ambience2.prototype.resize = function(w, h) {
          this.setSize(w, h);
          this.create();
        };
        Ambience2.prototype.create = function() {
          this.cur = new Uint8Array(this.w * this.h).fill(1);
          this.other = new Uint8Array(this.w * this.h).fill(1);
          this.pending = false;
          this.initPreset(this.base);
        };
        Ambience2.prototype.setPreset = function(n) {
          var _a;
          n = n | 0;
          if (n < 0 || n >= PRESET_NAMES3.length)
            return false;
          this.preset = n;
          _a = VARIANTS[n], this.base = _a[0], this.v9 = _a[1], this.oldNiagara = _a[2], this.rndN = _a[3];
          this.initPreset(this.base);
          return true;
        };
        Ambience2.prototype.buildPalette = function(c) {
          var P3 = this.pal;
          for (var seg = 0; seg < 2; seg++) {
            var a = c[seg * 2], b = c[seg * 2 + 1];
            var d0 = ((b & 255) - (a & 255)) * K127;
            var d1 = ((b >> 8 & 255) - (a >> 8 & 255)) * K127;
            var d2 = ((b >> 16 & 255) - (a >> 16 & 255)) * K127;
            for (var i = 0; i < 127; i++) {
              var o = (1 + seg * 127 + i) * 4;
              P3[o] = (i * d2 | 0) + (a >> 16);
              P3[o + 1] = (i * d1 | 0) + (a >> 8);
              P3[o + 2] = (i * d0 | 0) + a;
            }
          }
          for (var i = 0; i < 256; i++)
            this.pal32[i] = P3[i * 4 + 2] << 16 | P3[i * 4 + 1] << 8 | P3[i * 4];
        };
        Ambience2.prototype.startFade = function(to, dur) {
          if (this.fading) {
            this.snap.set(this.lerp);
            this.from = this.snap;
          } else
            this.from = this.target;
          this.fadeT = 0;
          this.target = to;
          this.fading = true;
          this.fadeStep = F2(1 / dur);
        };
        Ambience2.prototype.fadeStepRender = function() {
          var s = this.fadeStep + this.fadeT;
          this.fadeT = F2(s);
          if (!(s < 1)) {
            this.fadeT = 1;
            this.fading = false;
            this.buildPalette(this.target);
            return;
          }
          var t = this.fadeT, o = this.from, n = this.target, L = this.lerp;
          L[0] = lerpColor(o[0], n[0], t);
          L[2] = lerpColor(o[2], n[2], t);
          L[1] = lerpColor(o[1], n[1], t);
          L[3] = lerpColor(o[3], n[3], t);
          this.buildPalette(L);
        };
        Ambience2.prototype.schedulePalette = function(base, count) {
          if (this.palBase === base) {
            if (this.fading)
              return;
            if (--this.palCountdown > 0)
              return;
          }
          this.palCountdown = A.rand() % 500 + 100;
          var dur = this.palBase === base ? A.rand() % 800 + 200 : 200;
          var i = A.rand() % count + base;
          this.startFade(PALS.subarray(i * 4, i * 4 + 4), dur);
          this.palBase = base;
        };
        Ambience2.prototype.decayLut = function(lo, hi, d) {
          for (var i = lo; i <= hi; i++)
            this.lut[i] = i - d < 1 ? 1 : i - d & 255;
        };
        Ambience2.prototype.fadeLut = function(useLut) {
          for (var j = 0; j < 1280; j++) {
            var v = j / 5 | 0;
            if (useLut)
              v = this.lut[v];
            v &= 255;
            this.fade[j] = v === 0 ? 1 : v === 255 ? 254 : v;
          }
        };
        Ambience2.prototype.beatA = function(L) {
          if (this.peak0 > 200)
            this.peak0--;
          if (this.peak1 > 170)
            this.peak1--;
          var a = L.freq[0][1], b = L.freq[0][2];
          if (this.peak0 < a)
            this.peak0 = a;
          if (this.peak1 < b)
            this.peak1 = b;
          if (this.peak0 === a && this.peak1 === b) {
            this.peak1 = this.peak1 + 10 & 255;
            this.peak0 = this.peak0 + 10 & 255;
            return true;
          }
          return false;
        };
        Ambience2.prototype.beatB = function(L) {
          var f2 = L.freq[0];
          var s = 0, n = 0, hit = false;
          for (var i = 1; i <= 16; i++)
            s += f2[i];
          for (var i = 0; i < 80; i++)
            if (s > this.hist[i] && ++n > 60) {
              hit = true;
              break;
            }
          this.hist[this.histPos] = s;
          if (++this.histPos === 80)
            this.histPos = 0;
          return hit;
        };
        Ambience2.prototype.swap = function() {
          var t = this.cur;
          this.cur = this.other;
          this.other = t;
        };
        Ambience2.prototype.warp = function(src, dst, m) {
          for (var i = 0, n = m.length; i < n; i++)
            dst[i] = src[m[i]];
        };
        Ambience2.prototype.blur = function(src, dst) {
          var w = this.w, h = this.h, T3 = this.fade;
          for (var y = 1; y < h - 1; y++) {
            for (var i = y * w + 1, e = y * w + w - 1; i < e; i++)
              dst[i] = T3[src[i + 1] + src[i - w] + src[i + w] + src[i - 1] + src[i]];
          }
        };
        Ambience2.prototype.edges = function(s, T3) {
          var w = this.w, h = this.h;
          for (var x = 0; x < w; x++)
            s[x] = T3[s[x]];
          for (var y = 1; y < h - 1; y++) {
            s[y * w] = T3[s[y * w]];
            s[y * w + w - 1] = T3[s[y * w + w - 1]];
          }
          for (var i = (h - 1) * w; i < h * w; i++)
            s[i] = T3[s[i]];
        };
        Ambience2.prototype.put = function(x, y, c) {
          this.cur[y * this.w + x] = c;
        };
        Ambience2.prototype.line = function(x0, y0, x1, y1, c) {
          var s = this.cur, w = this.w;
          var p = y0 * w + x0, dy = y1 - y0, sy = w, dx = x1 - x0, sx = 1, e = 0, n;
          if (dy < 0) {
            dy = -dy;
            sy = -w;
          }
          if (dx < 0) {
            dx = -dx;
            sx = -1;
          }
          if (dy < dx) {
            for (n = dx + 1; n > 0; n--) {
              s[p] = c;
              e += dy;
              p += sx;
              if (dx < e) {
                e -= dx;
                p += sy;
              }
            }
          } else {
            for (n = dy + 1; n > 0; n--) {
              s[p] = c;
              e += dx;
              p += sy;
              if (dy < e) {
                e -= dy;
                p += sx;
              }
            }
          }
        };
        Ambience2.prototype.lineClamped = function(x0, y0, x1, y1, c) {
          var w = this.w, h = this.h;
          if (x0 < 0)
            x0 = 0;
          else if (x0 >= w)
            x0 = w - 1;
          if (y0 < 0)
            y0 = 0;
          else if (y0 >= h)
            y0 = h - 1;
          if (x1 < 0)
            x1 = 0;
          else if (x1 >= w)
            x1 = w - 1;
          if (y1 < 0)
            y1 = 0;
          else if (y1 >= h)
            y1 = h - 1;
          this.line(x0, y0, x1, y1, c & 255);
        };
        Ambience2.prototype.border = function(c) {
          var w = this.w, h = this.h;
          this.line(0, 0, w - 1, 0, c);
          this.line(0, h - 1, w - 1, h - 1, c);
          this.line(0, 0, 0, h - 1, c);
          this.line(w - 1, 0, w - 1, h - 1, c);
        };
        Ambience2.prototype.wave2 = function(L) {
          return this.channels === 2 ? L.wave[1] : L.wave[0];
        };
        Ambience2.prototype.ringScope = function(L, rOut, rIn, lo, hi, lineOnly) {
          var wa = L.wave[0], wb = this.wave2(L), cx = this.cx, cy = this.cy, hh = this.h / 2 | 0;
          var crf = F2((hi & 255) - (lo & 255) + 1), rrf = F2(rOut - rIn), v9 = this.v9;
          var dot = true;
          for (var i = 1; i < 256; i++) {
            var ang = i * F256 * PI_F;
            var sn = wa[i - 1] * F256;
            var col = (crf * sn | 0) + lo;
            var rad = (rrf * sn | 0) + rIn;
            var c = v9 ? cos2(ang) : F2(cos2(ang)), se = sin2(ang), ss = v9 ? se : F2(se);
            var x = (c * rad | 0) + cx, y = trigTrunc(true, ang, rad) + cy;
            if (dot && !lineOnly)
              this.put(x, y, col & 255);
            else
              this.lineClamped(cx, cy, x, y, col);
            var sn2 = wb[i - 1] * F256;
            var col2 = (crf * sn2 | 0) + lo;
            var rad2 = (rrf * sn2 | 0) + rIn;
            var x2 = (c * rad2 | 0) + cx, y2 = hh - (ss * rad2 | 0);
            if (dot && !lineOnly)
              this.put(x2, y2, col2 & 255);
            else
              this.lineClamped(cx, cy, x2, y2, col2);
            dot = !dot;
          }
        };
        Ambience2.prototype.ring = function(L, R4, r0, lo, hi) {
          var wa = L.wave[0], wb = this.wave2(L), cx = this.cx, cy = this.cy, hh = this.h / 2 | 0;
          var Rf = F2(R4), span = hi - lo & 255, v9 = this.v9;
          var px1 = 0, py1 = 0, px2 = 0, py2 = 0;
          for (var i = 1; i < 256; i++) {
            var ang = i * F256 * PI_F;
            var sn = wa[i - 1] * F256;
            var rad = (Rf * sn | 0) + r0;
            var c = v9 ? cos2(ang) : F2(cos2(ang)), se = sin2(ang), ss = v9 ? se : F2(se);
            var x = (c * rad | 0) + cx, y = trigTrunc(true, ang, rad) + cy;
            if (i !== 1)
              this.lineClamped(px1, py1, x, y, (span * sn | 0) + lo);
            py1 = y;
            px1 = x;
            var sn2 = wb[i - 1] * F256;
            var rad2 = (Rf * sn2 | 0) + r0;
            var x2 = (c * rad2 | 0) + cx, y2 = hh - (ss * rad2 | 0);
            if (i !== 1)
              this.lineClamped(px2, py2, x2, y2, (span * sn2 | 0) + lo);
            px2 = x2;
            py2 = y2;
          }
        };
        Ambience2.prototype.waveLine = function(wave, yc, x0, x1, amp, c) {
          var scale = F2(amp * F256), base = yc - (amp >> 1);
          var py = (wave[0] * scale | 0) + base;
          if (this.w <= 256) {
            var step = F2(256 / (x1 - x0) * F256);
            var acc = 0;
            for (var x = x0 + 1; x < x1; x++) {
              var s = step + acc;
              acc = F2(s);
              var y = (wave[s * 256 | 0] * scale | 0) + base;
              this.line(x - 1, py, x, y, c);
              py = y;
            }
          } else {
            var span = F2(x1 - x0);
            var px = x0;
            for (var i = 1; i < 256; i++) {
              var x = (i * F256 * span | 0) + x0, y = (wave[i] * scale | 0) + base;
              this.line(px, py, x, y, c);
              px = x;
              py = y;
            }
          }
        };
        Ambience2.prototype.lineScope = function(wave, x0, y0, x1, y1, amp, c) {
          var dy = y1 - y0, dx = x1 - x0;
          var ang = Math.atan2(dy, dx) + HALF_PI_F;
          var cs = F2(cos2(ang)), sn = F2(sin2(ang));
          var half = Math.sqrt(dx * dx + dy * dy) * 0.5;
          var step = half * F256 / half;
          var ampf = F2(amp), hA = amp >> 1;
          var v = (wave[0] * F255 * ampf | 0) - hA;
          var px = (cs * v | 0) - (dx * 0 | 0) + x0, py = (v * sn | 0) - (dy * 0 | 0) + y0;
          var t = step;
          for (var i = 1; i < 256; i++) {
            v = (wave[i] * F255 * ampf | 0) - hA;
            var x = (dx * t | 0) + (cs * v | 0) + x0;
            var y = (dy * t | 0) + (v * sn | 0) + y0;
            this.lineClamped(px, py, x, y, c);
            px = x;
            py = y;
            t = t + step;
          }
        };
        Ambience2.prototype.spinScope = function(wave, a, len, cx, cy, amp, c) {
          var a2 = a + PI_F, half = len >> 1;
          var y1 = cy + trigTrunc(true, a2, half), x1 = cx + trigTrunc(false, a2, half);
          var y0 = cy + trigTrunc(true, a, half), x0 = cx + trigTrunc(false, a, half);
          this.lineScope(wave, x0, y0, x1, y1, amp, c);
        };
        Ambience2.prototype.sparkles = function(k) {
          var w = this.w, h = this.h, cx = this.cx, cy = this.cy;
          for (var i = 0; i < (w * h * k | 0); i++) {
            var rx = A.rand() % (w - 2) - cx, ry = A.rand() % (h - 2) - cy;
            var X = (A.rand() % 10 * 0.1 * rx | 0) + cx;
            var Y = (A.rand() % 10 * 0.1 * ry | 0) + cy;
            this.put(X - 1, Y, 180);
            this.put(X, Y - 1, 180);
            this.put(X, Y + 1, 180);
            this.put(X + 1, Y, 180);
            this.put(X, Y, 254);
          }
        };
        Ambience2.prototype.map = function(key, build) {
          if (!this.maps[key])
            this.maps[key] = build();
        };
        Ambience2.prototype.initPreset = function(n) {
          if (n === 0) {
            A.srand(Date.now() / 1e3 | 0);
            this.rndCount = this.rndLimit + 1;
            return;
          }
          if (this.pending)
            return;
          var w = this.w, h = this.h, s = this.w, key = w + "x" + h;
          if (key !== this.mapKey) {
            this.maps = {};
            this.mapKey = key;
          }
          switch (n) {
            case 1:
              this.decayLut(1, 127, 4);
              this.decayLut(128, 254, 2);
              this.fadeLut(true);
              this.map("swirl", function() {
                return swirlMap(w, h, s, F2(0.07), 1);
              });
              break;
            case 2:
              this.decayLut(1, 254, 1);
              this.fadeLut(false);
              this.map("warp", function() {
                return zoomMap(w, h, s, F2(-0.07), F2(w * F2(0.05)));
              });
              break;
            case 3:
              this.decayLut(1, 254, 2);
              this.fadeLut(true);
              this.map("anonA", function() {
                return zoomMap(w, h, s, F2(0.04), F2(w * F2(0.05)));
              });
              this.map("anonB", function() {
                return zoomMap(w, h, s, F2(-0.04), F2(w * F2(0.05)));
              });
              this.anonFlag = 1;
              break;
            case 4:
              this.decayLut(1, 254, 2);
              this.fadeLut(true);
              this.map("falloff", function() {
                return falloffMap(w, h, s, F2(-0.05), F2(-(w * F2(0.01))));
              });
              break;
            case 5:
              this.decayLut(1, 254, 1);
              this.fadeLut(true);
              this.map("water", function() {
                return rippleMap(w, h, s, F2(-5e-3), F2(h * F2(0.1)));
              });
              this.waterFlag = 1;
              break;
            case 6:
              this.decayLut(1, 254, 2);
              this.fadeLut(true);
              this.map("bubble", function() {
                return bubbleMap(w, h, s, 0);
              });
              this.bubbleFlag = 1;
              break;
            case 7:
              this.decayLut(1, 254, 8);
              this.lut2.set(this.lut);
              this.decayLut(1, 254, 1);
              this.fadeLut(true);
              this.map("dizzyA", function() {
                return dizzyMap(w, h, s, F2(-0.05));
              });
              this.map("dizzyB", function() {
                return dizzyMap(w, h, s, F2(0.05));
              });
              this.dizzyFlag = 1;
              break;
            case 8:
              this.decayLut(1, 254, 3);
              this.fadeLut(true);
              this.map("windmill", function() {
                return zoomMap(w, h, s, F2(-0.03), F2(w * F2(0.04)));
              });
              this.windAngle = 0;
              break;
            case 9:
              this.decayLut(1, 254, 5);
              this.fadeLut(false);
              this.map("niagara", function() {
                return niagaraMap(w, h, s, h * 0.025 | 0, 0.06 * h | 0);
              });
              this.niaMode = 0;
              this.niaPos = 0;
              this.niaFlag = 1;
              break;
            case 10:
              this.decayLut(1, 254, 2);
              this.fadeLut(true);
              this.map("blendA", function() {
                return blenderMap(w, h, s, F2(-0.08), 1, h * F2(0.1) | 0);
              });
              this.map("blendB", function() {
                return blenderMap(w, h, s, F2(0.08), 1, h * F2(0.1) | 0);
              });
              this.blendFlag = 1;
              break;
            case 11:
              this.decayLut(1, 254, 2);
              this.fadeLut(true);
              this.map("xA", function() {
                return zoomMap(w, h, s, F2(0.03), F2(w * F2(0.01)));
              });
              this.map("xB", function() {
                return zoomMap(w, h, s, F2(-0.03), F2(w * F2(0.01)));
              });
              this.xFlag = 1;
              this.xAngle = QUARTER_PI_BITS;
              break;
            case 12:
              this.decayLut(1, 254, 255);
              this.fadeLut(false);
              this.map("drain", function() {
                return zoomMap(w, h, s, F2(0.02), F2(-(w * (w > 500 ? F2(5e-3) : F2(0.01)))));
              });
              this.drainGrid = 0;
              this.drainAngle = 0;
              this.drainK = 0.75;
              this.drainFlag = 1;
              break;
            case 13:
              this.decayLut(1, 254, 1);
              this.fadeLut(true);
              this.thingAngle = QUARTER_PI_BITS;
              this.map("thingus", function() {
                return thingusMap(w, h, s, F2(0.2), w >> 3);
              });
              break;
          }
        };
        Ambience2.prototype.warpSwap = function(key) {
          this.warp(this.cur, this.other, this.maps[key]);
          this.swap();
        };
        Ambience2.prototype.blurSwap = function() {
          this.blur(this.cur, this.other);
          this.swap();
        };
        Ambience2.prototype.swirl = function(L) {
          var w = this.w, h = this.h, cx = this.cx, cy = this.cy;
          this.schedulePalette(0, 13);
          if (this.beatA(L)) {
            this.cur.fill(254);
            this.line(0, 0, w - 1, 0, 127);
            this.line(0, h - 1, w - 1, h - 1, 127);
            this.line(0, 0, 0, h - 1, 127);
            this.line(w - 1, 0, w - 1, h - 1, 127);
          }
          this.warpSwap("swirl");
          this.ringScope(L, cx - (cx >> 2), cx >> 2, 1, 127, false);
          this.blurSwap();
          this.edges(this.cur, this.lut);
          this.waveLine(L.wave[0], cy >> 1, 3, w - 4, cy >> 2, 127);
          this.waveLine(this.wave2(L), (cy >> 1) + cy, 3, w - 4, cy >> 2, 127);
        };
        Ambience2.prototype.warpPreset = function(L) {
          var R4 = this.cy >> 3;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            this.ring(L, R4, R4 - 2, 200, 254);
            this.ring(L, R4, R4 - 4, 200, 254);
            this.ring(L, R4, R4 - 6, 200, 254);
          }
          this.ring(L, R4, R4, 1, 254);
          this.warpSwap("warp");
          this.blurSwap();
          var s = this.cur, w = this.w, o = this.cy * w + this.cx;
          s[o] = 1;
          s[o - 1] = 1;
          s[o - w - 1] = 1;
          s[o - w] = 1;
          this.edges(s, this.lut);
        };
        Ambience2.prototype.anon = function(L) {
          var w = this.w, cy = this.cy;
          this.schedulePalette(13, 13);
          this.ringScope(L, cy >> 1, 0, 1, 254, false);
          this.warpSwap(this.anonFlag ? "anonB" : "anonA");
          this.waveLine(L.wave[0], cy, 3, w - 4, cy >> 1, 254);
          if (this.beatA(L)) {
            this.waveLine(L.wave[0], cy + 2, 3, w - 4, cy >> 1, 254);
            this.waveLine(L.wave[0], cy - 2, 3, w - 4, cy >> 1, 254);
            this.anonFlag = this.anonFlag ? 0 : 1;
          }
          this.blurSwap();
          this.edges(this.cur, this.lut);
        };
        Ambience2.prototype.falloff = function(L) {
          var w = this.w, h = this.h, cy = this.cy;
          this.schedulePalette(13, 13);
          this.warpSwap("falloff");
          if (this.beatB(L))
            this.waveLine(L.wave[0], cy, 3, w - 4, cy, 254);
          if (this.beatA(L)) {
            this.waveLine(L.wave[0], cy + 2, 3, w - 4, cy, 254);
            this.waveLine(L.wave[0], cy - 2, 3, w - 4, cy, 254);
          }
          this.blurSwap();
          this.line(0, 0, w - 1, 0, 254);
          this.line(0, h - 1, w - 1, h - 1, 254);
          this.line(0, 0, 0, h - 1, 254);
          this.line(1, 0, 1, h - 1, 254);
          this.line(2, 0, 2, h - 1, 254);
          this.line(w - 1, 0, w - 1, h - 1, 254);
          this.line(w - 2, 0, w - 2, h - 1, 254);
          this.line(w - 3, 0, w - 3, h - 1, 254);
        };
        Ambience2.prototype.water = function(L) {
          var cy = this.cy;
          this.schedulePalette(this.waterFlag ? 13 : 0, 13);
          if (this.beatA(L) && !this.fading) {
            var f2 = this.waterFlag;
            if (A.rand() % (f2 ? 4 : 2) === 0) {
              this.waterFlag = f2 ? 0 : 1;
              this.cur.fill(254);
            }
          }
          this.waveLine(L.wave[0], cy, 3, this.w - 4, cy >> 2, this.waterFlag ? 254 : 127);
          this.ring(L, cy - 1, 0, 127, 127);
          this.warpSwap("water");
          this.blurSwap();
          this.edges(this.cur, this.lut);
        };
        Ambience2.prototype.bubble = function(L) {
          var cy = this.cy;
          this.schedulePalette(this.bubbleFlag ? 13 : 0, 13);
          if (this.beatA(L) && !this.fading) {
            var f2 = this.bubbleFlag;
            if (A.rand() % (f2 ? 2 : 1) === 0)
              this.bubbleFlag = f2 ? 0 : 1;
          }
          this.ring(L, (cy >> 1) - (cy >> 3), 0, 254, 254);
          this.ring(L, cy >> 3, 0, 1, 1);
          this.warpSwap("bubble");
          this.blurSwap();
          this.border(1);
        };
        Ambience2.prototype.dizzy = function(L) {
          var w = this.w, h = this.h, cy = this.cy;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            this.dizzyFlag = this.dizzyFlag ? 0 : 1;
            this.line(0, 0, w - 1, 0, 254);
            this.line(0, h - 1, w - 1, h - 1, 254);
          }
          this.edges(this.cur, this.lut2);
          this.waveLine(L.wave[0], cy - (cy >> 1), 3, w - 4, cy - 2, 254);
          this.waveLine(this.wave2(L), (cy >> 1) + cy, 3, w - 4, cy - 2, 254);
          this.ringScope(L, cy >> 2, 0, 1, 254, false);
          this.warpSwap(this.dizzyFlag ? "dizzyA" : "dizzyB");
          this.blurSwap();
        };
        Ambience2.prototype.windmill = function(L) {
          var w = this.w, cx = this.cx, cy = this.cy;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            if (!this.fading && A.rand() % 8 === 0)
              this.cur.fill(254);
            this.sparkles(1e-3);
          }
          this.spinScope(L.wave[0], this.windAngle, w, cx, cy - (cy >> 2), cy >> 1, 254);
          this.spinScope(this.wave2(L), this.windAngle, w, cx, (cy >> 2) + cy, cy >> 1, 254);
          this.windAngle = F2(this.windAngle + F2(5e-3));
          this.warpSwap("windmill");
          this.blurSwap();
          this.border(1);
        };
        Ambience2.prototype.niagara = function(L) {
          var w = this.w, h = this.h;
          this.schedulePalette(this.niaFlag ? 13 : 0, 13);
          var hm1 = h - 1, amp = (w >> 3) + 1;
          var x = 0, y0 = 0;
          if (this.niaMode === 0) {
            x = w >> 1;
            y0 = this.niaPos - h;
            if (++this.niaPos >= h) {
              this.niaMode = 1;
              this.niaPos = 0;
            }
          } else if (this.niaMode === 1) {
            x = (w >> 1) - this.niaPos;
            y0 = 1;
            this.niaPos++;
            if (x <= (w >> 4) + 2)
              this.niaMode = 2;
          } else if (this.niaMode === 2) {
            x = (w >> 4) + 2;
            y0 = 1;
          }
          if (this.beatA(L)) {
            for (var k = 0, xx = x + 4; k < 8; k++, xx++) {
              this.lineScope(L.wave[0], xx, y0, xx, hm1 + y0, amp, 254);
              this.lineScope(this.wave2(L), w - xx, y0, w - xx, hm1 + y0, amp, 254);
            }
            for (var n = A.rand() % 10 + 1; n > 0; n--) {
              this.put(0, A.rand() % h, 254);
              this.put(A.rand() % w, h - 1, 254);
              this.put(A.rand() % w, h - 1, 254);
              this.put(w - 1, A.rand() % h, 254);
            }
            if (this.niaMode === 2) {
              if (this.oldNiagara)
                A.rand();
              if (A.rand() % 16 === 0)
                this.cur.fill(A.rand() % 127 + 127);
              if (A.rand() % 4 === 0) {
                this.line(0, y0, 0, hm1, 254);
                this.line(w - 1, y0, w - 1, hm1, 254);
              }
              if (A.rand() % 4 === 0)
                this.niaFlag = this.niaFlag ? 0 : 1;
            }
          }
          this.edges(this.cur, this.lut);
          if (this.beatB(L)) {
            for (var k = 0, xx = x; k < 3; k++, xx++) {
              this.lineScope(L.wave[0], xx, y0, xx, y0 + hm1, amp, 254);
              this.lineScope(this.wave2(L), w - xx, y0, w - xx, y0 + hm1, amp, 254);
            }
          }
          this.warpSwap("niagara");
          this.blurSwap();
        };
        Ambience2.prototype.blender = function(L) {
          var w = this.w, cy = this.cy;
          this.schedulePalette(13, 13);
          if (this.beatA(L))
            this.blendFlag = this.blendFlag ? 0 : 1;
          this.blurSwap();
          this.warpSwap(this.blendFlag ? "blendA" : "blendB");
          this.waveLine(L.wave[0], cy - 1, 3, w - 4, cy >> 1, 254);
          this.waveLine(L.wave[0], cy, 3, w - 4, cy >> 1, 254);
          this.waveLine(L.wave[0], cy + 1, 3, w - 4, cy >> 1, 254);
        };
        Ambience2.prototype.xMarks = function(L) {
          var w = this.w, cx = this.cx, cy = this.cy;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            if (A.rand() % 20 === 0)
              this.cur.fill(254);
            if (A.rand() % 5 === 0)
              this.xFlag = this.xFlag ? 0 : 1;
            if (A.rand() % 5 === 0)
              this.sparkles(4e-3);
          }
          this.blurSwap();
          if (this.xFlag) {
            this.warp(this.cur, this.other, this.maps.xB);
            this.xAngle = F2(this.xAngle + F2(0.01));
          } else {
            this.warp(this.cur, this.other, this.maps.xA);
            this.xAngle = F2(this.xAngle - F2(0.01));
          }
          this.swap();
          if (this.beatB(L)) {
            this.spinScope(L.wave[0], this.xAngle, w, cx, cy, cy >> 1, 254);
            this.spinScope(this.wave2(L), F2(this.xAngle + HALF_PI_F), w, cx, cy, cy >> 1, 254);
          }
          this.border(1);
        };
        Ambience2.prototype.drain = function(L) {
          var w = this.w, h = this.h, cx = this.cx, cy = this.cy, k = this.drainK;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            if ((k >= F2(0.75) || k <= F2(-0.75)) && A.rand() % 5 === 0)
              this.drainFlag = this.drainFlag ? 0 : 1;
            if (A.rand() % 10 === 0)
              this.drainGrid += 20;
          }
          if (this.drainFlag) {
            if (k < F2(0.75))
              this.drainK = F2(k + F2(0.01));
          } else if (k > F2(-0.75))
            this.drainK = F2(k - F2(0.01));
          this.blurSwap();
          this.edges(this.cur, this.lut);
          this.warpSwap("drain");
          var a = this.drainAngle, a2 = F2(a + HALF_PI_F);
          var r = cy * this.drainK;
          this.spinScope(L.wave[0], a2, h, w - trigTrunc(false, a, r) - cx, h - trigTrunc(true, a, r) - cy, cy >> 2, 254);
          this.spinScope(this.wave2(L), a2, h, trigTrunc(false, a, r) - cx + w, trigTrunc(true, a, r) - cy + h, cy >> 2,
          254);
          this.edges(this.cur, this.lut);
          if (this.drainGrid) {
            for (var x = 25; x < w - 2; x += 25) {
              for (var y = 25; y < h - 2; y += 25) {
                this.put(x - 1, y, 254);
                this.put(x + 1, y, 254);
                this.put(x, y, 254);
                this.put(x, y - 1, 254);
                this.put(x, y + 1, 254);
              }
            }
            this.drainGrid--;
          }
          this.drainAngle = F2(a + F2(0.01));
        };
        Ambience2.prototype.thingus = function(L) {
          var w = this.w, cx = this.cx, cy = this.cy;
          this.schedulePalette(13, 13);
          if (this.beatA(L)) {
            if (A.rand() % 15 === 0)
              this.cur.fill(254);
            this.sparkles(4e-3);
          }
          this.blurSwap();
          this.warp(this.cur, this.other, this.maps.thingus);
          this.thingAngle = F2(this.thingAngle - F2(0.03));
          this.swap();
          if (this.beatB(L)) {
            this.spinScope(L.wave[0], this.thingAngle, w, cx, cy, cy >> 1, 254);
            this.spinScope(this.wave2(L), F2(this.thingAngle + HALF_PI_F), w, cx, cy, cy >> 1, 254);
          }
          this.border(1);
        };
        Ambience2.prototype.random = function(L) {
          if (++this.rndCount >= this.rndLimit) {
            var prev = this.rndSub;
            this.rndCount = 0;
            do
              this.rndSub = A.rand() % this.rndN + 1;
            while (this.rndSub === prev);
            this.rndLimit = A.rand() % 1100 + 400;
            this.initPreset(this.rndSub);
          }
          this.run(this.rndSub, L);
        };
        Ambience2.prototype.run = function(n, L) {
          switch (n) {
            case 0:
              this.random(L);
              break;
            case 1:
              this.swirl(L);
              break;
            case 2:
              this.warpPreset(L);
              break;
            case 3:
              this.anon(L);
              break;
            case 4:
              this.falloff(L);
              break;
            case 5:
              this.water(L);
              break;
            case 6:
              this.bubble(L);
              break;
            case 7:
              this.dizzy(L);
              break;
            case 8:
              this.windmill(L);
              break;
            case 9:
              this.niagara(L);
              break;
            case 10:
              this.blender(L);
              break;
            case 11:
              this.xMarks(L);
              break;
            case 12:
              this.drain(L);
              break;
            case 13:
              this.thingus(L);
              break;
          }
        };
        Ambience2.prototype.render = function(L) {
          if (!L)
            return this.last;
          if (this.pending)
            this.create();
          if (L.state === 0) {
            if (--this.stopCount < 1) {
              this.out.fill(this.pal32[1]);
              return this.last = { w: this.w, h: this.h, px: this.out };
            }
            this.blurSwap();
            this.border(1);
          } else if (L.state === 2) {
            if (this.fading)
              this.fadeStepRender();
            this.stopCount = 300;
            this.frame++;
            this.run(this.base, L);
          }
          var w = this.w, h = this.h, s = this.cur, p = this.pal32, o = this.out;
          for (var y = 0; y < h; y++) {
            var src = (h - 1 - y) * w, dst = y * w;
            for (var x = 0; x < w; x++)
              o[dst + x] = p[s[src + x]];
          }
          return this.last = { w: w, h: h, px: o };
        };
        Ambience2.prototype.debug = function() {
          return {
            engine: "Ambience",
            preset: this.preset,
            presetName: PRESET_NAMES3[this.preset],
            random: this.base === 0 ? PRESET_NAMES3[this.rndSub] + " " + this.rndCount + "/" + this.rndLimit : null,
            size: this.w + "x" + this.h,
            frame: this.frame,
            palette: this.fading ? "fade " + this.fadeT.toFixed(3) : "next in " + this.palCountdown
          };
        };
        Ambience2.PRESET_NAMES = PRESET_NAMES3;
        Ambience2.RESOLUTIONS = RESOLUTIONS;
        return Ambience2;
      })();
      Ambience.prototype.presetNames = PRESET_NAMES3;
      A.Ambience = Ambience;
    }
  });

  // upstream/visualizers/src/plenoptic/x87.ts
  function twoSum(a, b, o) {
    var s = a + b, bb = s - a;
    o[0] = s;
    o[1] = a - (s - bb) + (b - bb);
  }
  function twoProd(a, b, o) {
    var p = a * b;
    var t = SPLIT2 * a, ah = t - (t - a), al = a - ah;
    var u2 = SPLIT2 * b, bh = u2 - (u2 - b), bl = b - bh;
    o[0] = p;
    o[1] = ah * bh - p + ah * bl + al * bh + al * bl;
  }
  function mulDD(ah, al, bh, bl, o) {
    twoProd(ah, bh, U);
    var lo = U[1] + (ah * bl + al * bh);
    twoSum(U[0], lo, o);
  }
  function addDD(ah, al, bh, bl, o) {
    twoSum(ah, bh, U);
    var lo = U[1] + al + bl;
    twoSum(U[0], lo, o);
  }
  function round64(hi, lo, o) {
    if (hi === 0) {
      o[0] = 0;
      o[1] = 0;
      return;
    }
    BITS[0] = hi;
    var e = (W[1] >>> 20 & 2047) - 1023;
    if (W[0] === 0 && (W[1] & 1048575) === 0 && lo < 0 !== hi < 0)
      e--;
    var g = Math.pow(2, e - 63);
    var q = lo / g, n = Math.round(q);
    if (n - q === 0.5 && n & 1)
      n--;
    o[0] = hi;
    o[1] = n * g;
  }
  function sincos87(x, out) {
    var k = 0, rh = x, rl = 0;
    if (Math.abs(x) > 0.7853981633974483) {
      k = Math.round(x * 0.6366197723675814);
      twoSum(x, -k * C12, R);
      twoSum(R[0], -k * C22, T);
      twoSum(T[0], T[1] + R[1], R);
      rh = R[0];
      rl = R[1];
    }
    mulDD(rh, rl, rh, rl, S22);
    var r2h = S22[0], r2l = S22[1];
    var th = rh, tl = rl, sh = rh, sl = rl, n;
    for (n = 1; n < 16; n++) {
      mulDD(th, tl, r2h, r2l, TT);
      var d = -(2 * n) * (2 * n + 1);
      th = TT[0] / d;
      tl = (A.fma(-th, d, TT[0]) + TT[1]) / d;
      addDD(sh, sl, th, tl, SUM);
      sh = SUM[0];
      sl = SUM[1];
    }
    var ch = 1, cl = 0;
    th = 1;
    tl = 0;
    for (n = 1; n < 16; n++) {
      mulDD(th, tl, r2h, r2l, TT);
      var d2 = -(2 * n - 1) * (2 * n);
      th = TT[0] / d2;
      tl = (A.fma(-th, d2, TT[0]) + TT[1]) / d2;
      addDD(ch, cl, th, tl, SUM);
      ch = SUM[0];
      cl = SUM[1];
    }
    var q = (k % 4 + 4) % 4, a, b, c2, d3;
    if (q === 0) {
      a = sh;
      b = sl;
      c2 = ch;
      d3 = cl;
    } else if (q === 1) {
      a = ch;
      b = cl;
      c2 = -sh;
      d3 = -sl;
    } else if (q === 2) {
      a = -sh;
      b = -sl;
      c2 = -ch;
      d3 = -cl;
    } else {
      a = -ch;
      b = -cl;
      c2 = sh;
      d3 = sl;
    }
    round64(a, b, R);
    out[0] = R[0];
    out[1] = R[1];
    round64(c2, d3, R);
    out[2] = R[0];
    out[3] = R[1];
  }
  function mulExt(m, hi, lo) {
    return lo === 0 ? m * hi : A.fma(m, hi, m * lo);
  }
  var SPLIT2, C12, C22, T, U, BITS, W, R, S22, TT, SUM;
  var init_x87 = __esm({
    "upstream/visualizers/src/plenoptic/x87.ts": function() {
      init_ns();
      init_rand();
      SPLIT2 = 134217729;
      C12 = 1.5707963267341256;
      C22 = 6077100506303966e-26;
      T = new Float64Array(2);
      U = new Float64Array(2);
      BITS = new Float64Array(1);
      W = new Uint32Array(BITS.buffer);
      R = new Float64Array(2);
      S22 = new Float64Array(2);
      TT = new Float64Array(2);
      SUM = new Float64Array(2);
    }
  });

  // upstream/visualizers/src/battery/x87.ts
  function twoProd2(a, b, o) {
    var p = a * b;
    var t = SPLIT3 * a, ah = t - (t - a), al = a - ah;
    var u2 = SPLIT3 * b, bh = u2 - (u2 - b), bl = b - bh;
    o[0] = p;
    o[1] = ah * bh - p + ah * bl + al * bh + al * bl;
  }
  function twoSum2(a, b, o) {
    var s = a + b, bb = s - a;
    o[0] = s;
    o[1] = a - (s - bb) + (b - bb);
  }
  function round642(hi, lo, o) {
    if (hi === 0) {
      o[0] = 0;
      o[1] = 0;
      return;
    }
    BITS2[0] = hi;
    var e = (W2[1] >>> 20 & 2047) - 1023;
    if (W2[0] === 0 && (W2[1] & 1048575) === 0 && lo < 0 !== hi < 0)
      e--;
    var g = Math.pow(2, e - 63);
    var q = lo / g, n = Math.round(q);
    if (n - q === 0.5 && n & 1)
      n--;
    o[0] = hi;
    o[1] = n * g;
  }
  function atan2_87(y, x, out) {
    var t0 = Math.atan2(y, x);
    if (y === 0 && x < 0) {
      out[0] = t0;
      out[1] = t0 < 0 ? -PI64_LO : PI64_LO;
      return;
    }
    if (y === 0 || x === 0 || !isFinite(t0)) {
      out[0] = t0;
      out[1] = 0;
      return;
    }
    sincos87(t0, SC);
    var s = SC[0] + SC[1], sl = SC[1] - (s - SC[0]), c = SC[2] + SC[3], cl = SC[3] - (c - SC[2]);
    twoProd2(y, c, P);
    twoProd2(x, s, Q);
    var num = P[0] - Q[0] + (P[1] - Q[1]) + (y * cl - x * sl);
    var den = x * c + y * s;
    twoSum2(t0, num / den, R2);
    round642(R2[0], R2[1], out);
  }
  function tan87(x, out) {
    sincos87(x, SC);
    var sh = SC[0], sl = SC[1], ch = SC[2], cl = SC[3];
    var q1 = sh / ch;
    twoProd2(q1, ch, P);
    var rem = sh - P[0] - P[1] + sl - q1 * cl;
    twoSum2(q1, rem / ch, R2);
    round642(R2[0], R2[1], out);
  }
  var SPLIT3, BITS2, W2, PI64_LO, SC, P, Q, R2;
  var init_x872 = __esm({
    "upstream/visualizers/src/battery/x87.ts": function() {
      init_ns();
      init_rand();
      init_x87();
      SPLIT3 = 134217729;
      BITS2 = new Float64Array(1);
      W2 = new Uint32Array(BITS2.buffer);
      PI64_LO = 565 * Math.pow(2, -62);
      SC = new Float64Array(4);
      P = new Float64Array(2);
      Q = new Float64Array(2);
      R2 = new Float64Array(2);
    }
  });

  // upstream/visualizers/src/battery/msvcrt.ts
  function dd(hex) {
    var h = hex.split(" "), o = new Float64Array(h.length);
    for (var i = 0; i < h.length; i++) {
      W3[1] = parseInt(h[i].slice(0, 8), 16);
      W3[0] = parseInt(h[i].slice(8), 16);
      o[i] = BITS3[0];
    }
    return o;
  }
  function twoProd3(a, b, o) {
    var p = a * b;
    var t = SPLIT4 * a, ah = t - (t - a), al = a - ah;
    var u2 = SPLIT4 * b, bh = u2 - (u2 - b), bl = b - bh;
    o[0] = p;
    o[1] = ah * bh - p + ah * bl + al * bh + al * bl;
  }
  function twoSum3(a, b, o) {
    var s = a + b, bb = s - a;
    o[0] = s;
    o[1] = a - (s - bb) + (b - bb);
  }
  function atanDD(p, q, o) {
    var th = p / q;
    twoProd3(th, q, TP);
    var tl = (p - TP[0] - TP[1]) / q;
    var k = Math.round(th * 64), c = k / 64, uh = th, ul = tl;
    if (k !== 0) {
      twoSum3(th - c, tl, TS);
      var n0 = TS[0], n1 = TS[1];
      twoProd3(th, c, TP);
      twoSum3(1, TP[0], TS);
      var d0 = TS[0], d1 = TS[1] + TP[1] + tl * c;
      uh = n0 / d0;
      twoProd3(uh, d0, TP);
      ul = (n0 - TP[0] - TP[1] + n1 - uh * d1) / d0;
    }
    twoProd3(uh, uh, TP);
    var s0 = TP[0], s1 = TP[1] + 2 * uh * ul;
    twoProd3(s0, uh, TP);
    var c0 = TP[0], c1 = TP[1] + s1 * uh + s0 * ul;
    var t3 = c0 / 3;
    twoProd3(t3, 3, TP);
    var t3l = (c0 - TP[0] - TP[1] + c1) / 3;
    var u2 = s0, tail = u2 * s0 * uh * (1 / 5 - u2 * (1 / 7 - u2 * (1 / 9 - u2 * (1 / 11 - u2 / 13))));
    twoSum3(uh, -t3, TS);
    var a0 = TS[0], a1 = TS[1] + (ul - t3l + tail);
    twoSum3(ATAN64[2 * k], a0, TS);
    var b1 = TS[1] + ATAN64[2 * k + 1] + a1;
    twoSum3(TS[0], b1, o);
  }
  function fpuFix(a, b) {
    if (a > 400 || b > 400 || a !== Math.floor(a) || b !== Math.floor(b))
      return 0;
    var g = a, h = b;
    while (h) {
      var t = g % h;
      g = h;
      h = t;
    }
    return FIX.get(a / g * 401 + b / g) || 0;
  }
  function round643(hi, lo, d, o) {
    BITS3[0] = hi;
    var e = (W3[1] >>> 20 & 2047) - 1023;
    if (W3[0] === 0 && (W3[1] & 1048575) === 0 && lo < 0 !== hi < 0)
      e--;
    var g = Math.pow(2, e - 63), q = lo / g, n = Math.round(q);
    if (n - q === 0.5 && n & 1)
      n--;
    twoSum3(hi, (n + d) * g, o);
  }
  function piMinus(rh, rl, o) {
    if (rh < Math.pow(2, -64)) {
      o[0] = Math.PI;
      o[1] = PI64_LO2;
      return;
    }
    var d = Wmp8BigInt.subtract(Wmp8BigInt.subtract(PI64_M, Wmp8BigInt.BigInt(rh * Math.pow(2, 128))), Wmp8BigInt.BigInt(
    rl * Math.pow(2, 128)));
    var sh = Wmp8BigInt.greaterThanOrEqual(d, Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.BigInt("129"))) ? Wmp8BigInt.
    BigInt("66") : Wmp8BigInt.BigInt("65"), m = Wmp8BigInt.signedRightShift(d, sh), rem = Wmp8BigInt.subtract(d, Wmp8BigInt.
    leftShift(m, sh)), half = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("1"), Wmp8BigInt.subtract(sh, Wmp8BigInt.BigInt("1")));
    if (Wmp8BigInt.greaterThan(rem, half) || Wmp8BigInt.truthy(Wmp8BigInt.equal(rem, half) && Wmp8BigInt.truthy(Wmp8BigInt.
    bitwiseAnd(m, Wmp8BigInt.BigInt("1")))))
      m = Wmp8BigInt.add(m, Wmp8BigInt.BigInt("1"));
    var scale = Math.pow(2, Wmp8BigInt.toNumber(sh) - 128), mh = Wmp8BigInt.signedRightShift(m, Wmp8BigInt.BigInt("11"));
    twoSum3(Wmp8BigInt.toNumber(Wmp8BigInt.leftShift(mh, Wmp8BigInt.BigInt("11"))) * scale, Wmp8BigInt.toNumber(Wmp8BigInt.
    subtract(m, Wmp8BigInt.leftShift(mh, Wmp8BigInt.BigInt("11")))) * scale, o);
  }
  function atan2Ext32(y, x, out) {
    var ny = y < 0 || Object.is(y, -0), nx = x < 0 || Object.is(x, -0), ay = Math.abs(y), ax = Math.abs(x);
    var h, l;
    if (y !== y || x !== x || ay === Infinity && ax === Infinity) {
      h = NaN;
      l = 0;
    } else if (ay === 0 || ax === Infinity) {
      h = nx ? Math.PI : 0;
      l = nx ? PI64_LO2 : 0;
    } else if (ax === 0 || ay === Infinity) {
      h = Math.PI / 2;
      l = PI64_LO2 / 2;
    } else if (ay / ax < Math.pow(2, -1e3)) {
      var t = ay * Math.pow(2, 600) / ax;
      h = nx ? Math.PI : t < Math.pow(2, -422) ? Math.trunc(t * Math.pow(2, 474)) * Math.pow(2, -600) * Math.pow(2, -474) :
      t * Math.pow(2, -600);
      l = nx ? PI64_LO2 : 0;
    } else {
      var p = Math.min(ay, ax), q = Math.max(ay, ax);
      if (q < Math.pow(2, -500)) {
        p *= Math.pow(2, 600);
        q *= Math.pow(2, 600);
      }
      BITS3[0] = q;
      var sc = Math.pow(2, 1023 - (W3[1] >>> 20 & 2047));
      atanDD(p * sc, q * sc, R3);
      if (ay > ax) {
        twoSum3(Math.PI / 2, -R3[0], TS);
        twoSum3(TS[0], TS[1] + (PIO2_LO - R3[1]), R3);
      }
      round643(R3[0], R3[1], fpuFix(ay, ax), R3);
      if (nx)
        piMinus(R3[0], R3[1], R3);
      h = R3[0];
      l = R3[1];
    }
    out[0] = ny ? -h : h;
    out[1] = ny ? -l : l;
  }
  function remNear(X, M3) {
    if (Wmp8BigInt.lessThan(X, Wmp8BigInt.BigInt("0")))
      return Wmp8BigInt.unaryMinus(remNear(Wmp8BigInt.unaryMinus(X), M3));
    var n = Wmp8BigInt.divide(X, M3), r = Wmp8BigInt.subtract(X, Wmp8BigInt.multiply(n, M3));
    return Wmp8BigInt.greaterThan(Wmp8BigInt.multiply(Wmp8BigInt.BigInt("2"), r), M3) || Wmp8BigInt.truthy(Wmp8BigInt.equal(
    Wmp8BigInt.multiply(Wmp8BigInt.BigInt("2"), r), M3) && Wmp8BigInt.truthy(Wmp8BigInt.bitwiseAnd(n, Wmp8BigInt.BigInt(
    "1")))) ? Wmp8BigInt.subtract(r, M3) : r;
  }
  function arg87(x) {
    var ax = Math.abs(x);
    if (!(ax >= Math.pow(2, 20)) || ax === Infinity)
      return x;
    BITS3[0] = ax;
    var e = (W3[1] >>> 20 & 2047) - 1075, X = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt(ax / Math.pow(2, e)), Wmp8BigInt.BigInt(
    e + 65));
    if (ax >= Math.pow(2, 63))
      X = remNear(X, PI64_2_62);
    var r = Wmp8BigInt.toNumber(remNear(X, PI66X4)) * Math.pow(2, -65);
    return x < 0 ? -r : r;
  }
  function sinExt32(x, out) {
    if (Math.abs(x) < Math.pow(2, -32)) {
      out[0] = x;
      out[1] = x * 0;
      return;
    }
    sincos87(arg87(x), SC2);
    out[0] = SC2[0];
    out[1] = SC2[1];
  }
  function cosExt32(x, out) {
    sincos87(arg87(x), SC2);
    out[0] = SC2[2];
    out[1] = SC2[3];
  }
  function tanExt32(x, out) {
    if (Math.abs(x) < Math.pow(2, -32)) {
      out[0] = x;
      out[1] = x * 0;
      return;
    }
    tan87(arg87(x), out);
  }
  function atan2_32(y, x) {
    atan2Ext32(y, x, E);
    return E[0] + E[1];
  }
  function f32Ext(hi, lo) {
    var f2 = Math.fround(hi);
    if (lo === 0 || f2 === hi)
      return f2;
    var g = hi + (hi - f2);
    if (Math.fround(g) !== g)
      return f2;
    return lo > 0 === g > f2 ? g : f2;
  }
  var SPLIT4, PI64_LO2, PIO2_LO, BITS3, W3, ATAN64, TP, TS, FIX, PI64_M, R3, SC2, PI66X4, PI64_2_62, E;
  var init_msvcrt = __esm({
    "upstream/visualizers/src/battery/msvcrt.ts": function() {
      init_x872();
      SPLIT4 = 134217729;
      PI64_LO2 = 565 * Math.pow(2, -62);
      PIO2_LO = 6123233995736766e-32;
      BITS3 = new Float64Array(1);
      W3 = new Uint32Array(BITS3.buffer);
      ATAN64 = dd("0000000000000000 0000000000000000 3f8fff555bbb729b bc2220c39d4dff50 3f9ffd55bba97625 bc35ec431444912c\
 3fa7fb818430da2a bc086ef8f794f105 3faff55bb72cfdea bc3c934d86d23f1d 3fb3f59f0e7c559d 3c5ac4ce285df847 3fb7ee182602f10f \
bc5cfb654c0c3d98 3fbbe39ebe6f07c3 3c5f7b8f29a05987 3fbfd5ba9aac2f6e bc4cd37686760c17 3fc1e1fafb043727 bc4b485914dacf8c 3\
fc3d6eee8c6626c 3c661a3b0ce9281b 3fc5c9811e3ec26a bc5054ab2c010f3d 3fc7b97b4bce5b02 3c5347b0b4f881ca 3fc9a6a8e96c8626 3c\
4cf601e7b4348e 3fcb90d7529260a2 3c217b10d2e0e5ab 3fcd77d5df205736 3c6c648d1534597e 3fcf5b75f92c80dd 3c68ab6e3cf7afbd 3fd\
09dc597d86362 3c762e47390cb865 3fd18bf5a30bf178 3c630ca4748b1bf9 3fd278372057ef46 bc7077cdd36dfc81 3fd362773707ebcc bc69\
63a544b672d8 3fd44aa436c2af0a bc75d5e43c55b3ba 3fd530ad9951cd4a bc62566480884082 3fd614840309cfe2 bc7a725715711f00 3fd6f\
61941e4def1 bc7c63aae6f6e918 3fd7d5604b63b3f7 3c769c885c2b249a 3fd8b24d394a1b25 3c7b6d0ba3748fa8 3fd98cd5454d6b18 3c79e6\
c988fd0a77 3fda64eec3cc23fd bc724dec1b50b7ff 3fdb3a911da65c6c 3c7ae187b1ca5040 3fdc0db4c94ec9f0 bc7cc1ce70934c34 3fdcde5\
3432c1351 bc7a2cfa4418f1ad 3fddac670561bb4f 3c7a2b7f222f65e2 3fde77eb7f175a34 3c70e53dc1bf3435 3fdf40dd0b541418 bc6a3992\
dc382a23 3fe0039c73c1a40c bc8b32c949c9d593 3fe0657e94db30d0 bc7d5b495f6349e6 3fe0c6145b5b43da 3c5974fa13b5404f 3fe1255d9\
bfbd2a9 bc52bdaee1c0ee35 3fe1835a88be7c13 3c8c621cec00c301 3fe1e00babdefeb4 bc5928df287a668f 3fe23b71e2cc9e6a 3c6c421c9f\
38224e 3fe2958e59308e31 bc709e73b0c6c087 3fe2ee628406cbca 3c8c5d5e9ff0cf8d 3fe345f01cce37bb 3c81021137c71102 3fe39c391cd\
4171a bc82304331d8bf46 3fe3f13fb89e96f4 3c7ecf8b492644f0 3fe445065b795b56 bc7f76d0163f79c8 3fe4978fa3269ee1 3c72419a87f2\
a458 3fe4e8de5bb6ec04 3c84a33dbeb3796c 3fe538f57b89061f bc81bb74abda520c 3fe587d81f732fbb bc75e5c9d8c5a950 3fe5d58987169\
b18 3c60028e4bc5e7ca 3fe6220d115d7b8e bc62b785350ee8c1 3fe66d663923e087 bc76ea6febe8bbba 3fe6b798920b3d99 bc8a80386188c5\
0e 3fe700a7c5784634 bc78c34d25aadef6 3fe748978fba8e0f 3c47b2a6165884a1 3fe78f6bbd5d315e 3c8406a089803740 3fe7d528289fa09\
3 3c8560821e2f3aa9 3fe819d0b7158a4d bc7bf76229d3b917 3fe85d69576cc2c5 3c66b66e7fc8b8c3 3fe89ff5ff57f1f8 bc855b9a5e177a1b\
 3fe8e17aa99cc05e bc7ec182ab042f61 3fe921fb54442d18 3c81a62633145c07");
      TP = new Float64Array(2);
      TS = new Float64Array(2);
      FIX = /* @__PURE__ */ new Map();
      (function() {
        var s = "NYAOBeBAAQACAYAOAIASBMAoAaACBKAuAQAIAGA8AsBIASBABQBoAoAEC4A4AwAsAEA4BMCIBMA4AEBaBWBCAwAkAGA8AWAYAIAEAkA\
CAeA2C4BkAgAUAEBMBQBwCYAQBGAeBUBCAYBSAIBCBABCAsF1AXBwBgCEBUDhA+A8CnAEAUAaACAaAkAaAIA4AIAkA2AQAEAQAcA2ACBGBGC8AQDoBgAEAMA\
gFLAUAYCEBFASAOAqBMCQAMAUAYB7GfBUCUAgAIBbCaBHBCACBgAyBwAICaD0BsEUAYB4AYAIAMA1BkBiAMAuB5AiAYAwACAwAICKAcAIAeCTB7ARAEAgAYA\
jDYAkBoBwEtAUA1HSFcBMAYBoBAEzBZAEA9AUAkAMBNAeAsA6BoBGGJD3DdBPBkBOAzAyAOAiAICVACAuAMBwCcEFA4A7AoB8AQAQAsBhAdBtA5BoBPAKAUA\
cHvAZAgDQEzAgAzAGAlCJEAAWAUAcACAvBUAwAWAiHXAwEnA5ABA0FUBPAgFbCVI5BeBcAcBiAeAkB5BIAMBGBfDyCAHEAIBDALAuA0AWA0AGAGATA2B9BfB\
EAMAMAKAkAEASAEAWAhAGAGESAZC7AEBhBQDnALAjA8AWBjAoBTAWDzAmASACAkBLC8CsCYBFAIA0BcDcAFB3BrAYCvAyA8A2EFBdAQAzBQC9AIB5AqAQAdC\
5DYAEAKEJDbI1AzA9ADAVBxBKB9AxAwAgAYBuAlAYB4AgCjB9F0BFCiBaA4DAAGBODXAkAXE1BYA/FpA9ACAUBVAhACDDAJACAcBAAICcAlAUCRHYD/AZAFA\
MAGEEAYAQCPDQA+BZB3B8AMA1AIC3FiDSALCnAwEjAYE8AwBnErAkBHBsA6AeAEAKArCdAOAMAsAaBQAICEFBBwAIAXAYDrAcB3DmA7DtAMAqFTBrBRGRE4B\
bGcDMFjAIAYAIBcBlABAFARAhA9COBkA3AQBKFYDLC5CDHVBLF4AaC3C/AcCJCXAYFkBLB3BrA2A9AYAiBvAwELBwCVBXAEC2AEDeB2BjAWASBIACGlCYHmB\
4AUEZAQAEAQAOByBpBRAEAcAwBvHoBOA/ALAFAlARAkE9ACC/BbB9BnAMAQAYEhAYCUAbCbDjAvAlAmAwBBCcAfC0A9AbGJDaCmCjBSAEAEAKAIAiBhAeCAA\
KAPB6CgBcAEAMCYAUBBAUCjDBBPBgB8AYEbIJCNAMDEAzAHCHAYB3CJAKBxAGB+BwAUGnAsFIAGAGAaBiCrBDAoAcAWAiAEAnAEAUAiAqCUAPAEAxDPCwAgA\
MAYAhAcAcC4ASAbA9BxCqAeBGEeC5ALDFALAEENAgCbB/ADAYD4AIBIAMAIAeNJCJA9A6ALB0AqB9CLASAaAQBdCpAYBNBvAUEwFaAbBXAsDqBUAEA9DGBMA\
QAsFnBUCMAvAjATAjA/AUDSBVAQA4AOAIA2BfCMAQEnAMBwFUA1BGA3AQAEAsDIBaAeAyAxC3A5AcErBsAcAcBJCjBdAGBTAcCSArAdAQCeBBBuAPHoFBAoA\
MErAfC3AUAoBaNyAUAOAJASANA/A/AWCQArBXBMAwAiCFAIAfAEFQBoBkA4AgAsAYBhAFChArAGAcD8AeA8AsBqCQBJAXAoGcAIENAjBAAcBaB7ALFYDoCQC\
0BUCnAMCWBRCOAfAcB9A6AEAaB9BbGUFTAkCRAiAaHUFcAoEAEPAgA6AuAIAEAjAuECAcASAQAOAMNgCcAGAuACDSB6AEBNAPAIACBUDXAoAoCPAoAIAQCMC\
MCcBiCDA9ByBSG/BACjCEC0DtAeAmAKBxA4COAaAVBFAcAcA4CnB4JrAdE/AeBaAoAJAWASAtCnBnEoFEAYB5AWAFAaAwATAkAWBHAIBUAGE8AgJ9EwADAeA\
VCIA/AUCyFhAYAXBFCnDAAdC7BDAWBHC8DGACAUBJAGAzAMA6C1AUAzC4AEDpB3BHBmAlAHCOEZBIDEBUAUBpCLAEA0B0D8AZAeA1AZAFAaAKAWAnB1DABFA\
5CXIvEZAxAEBCBTB9AWCKF8ApBIBAG7B1AuAUBRAVC3EaAiCwApBkFbAIAMDaA0AZAZBnAMCnBgBUBuDNBgAELGAgAGAYBgAdAyAMAOAuACDXAwB3BlAsALA\
oA1B/AYAYGVA+AEAMBKAjANCNITBUDXAoAMAcH5APAaC0AIAMACAGAGAIAoCGCaB9AsAkCUBDF4CJAPAGCJAKASAIC3BeAGAmAmD2AZAHBIARAgB/AQBgFtB\
KDYAYAdBCASAqAiA8EFAvBMAMA5CrDsAEBGBMAFCeDFBcCuBBC/AEAsBUAlC/FrBQAXAIA1AoAIAuBGBVAMAaAQAyGkAZCIAEE/AcBwBpBaAvALDfEgChAzB\
IClAzA0AMBwCkCIAkCBAuBrBSCOASAqEDB4CbAYA0F1BMASAQAkJxCREHAsDmDEArCGCxAYAmAGAeB8C7C0AQB/AoBwD4BxB4ADAvClBEAgHsEcFNBSAHAXB\
CAJAPAaAaAKBbAEAEBgAIACCCAaAKAIFZDvGlAEA4CmDvAeBoBYCxFHEIBCA3A4ADARBABGDlAcCgCUCVATBNJBACAxAKCqACAWB1B8AaDYBdAgDcJtCzCdB\
IDbBcAEAXAgAYFQAkCqC5AeAGAEBIAICGBhBGASAWFFBgBDA1CEHWAEAjAKACAOAJAqAKAVBTBWAQA5AEAcAGAcAaAKDCEIAsIGE5ASASAhGlAMA4BXApCcA\
bDMDACWAHAIAPAMAQAhA4AoBsBRACAGAwF+BRAEA8AsCrAYGPAvAKAWCxCjBMFrFHAUBYB0AuCeAFAXAxACAYAEBBCRBJAEAIAKA4B4CBBvAsA1AvAdCXBkA\
UAsBMCdAcA8AZAXAGAKAKBWBRApAOAnBKAUH3ETAwFTB9CrA5AeAkBGACE7BAAQAMBwCDAsFDA8A3CDEzGQAtATCFDXBgAYCDBIBSAQAMATAaAPALBFAEIgA\
PBUCBCTG4EHDxGdBgGxBmAqAMAdA2AHAiBbCSB1AaEuBJAQAIAbBdDPGZAhAzAZACFeAOAoENBIAkFzDlB5AhAKACCCAKAaBaApAEBsAeBSDVAMAIALA4AFB\
AAYA0AQBoBfAwAsEoCFCDAjAIA5BgAMF5GTAEBKCGAUAlBRAzABAlBgBABdACAaAYAiAKAQAEAaDHAsAMAQA3B5AEGpC/ANA6AhBDBVA9AOC2GSA4AoD4A4C\
SA9ElALAeAOAkCPAMFuAtAHBBB4DDBUErAQA6AHARAQACAfAEAvCABRAqAuAeCYDYEsA8AkAkAQBAB3AZAyBRAsBcAWC1BQAOCNEnAEAdDEAjC0A9B6CgALA\
YBbAOCJAWAGAYFsA1ATBVFPEvAfAfBPAMAkA/BiAxAWBEAECRAMCzAZAECYGBBcBqApAfAVBNAFAIGpAQAEBcBxAPAhLuARAkAfAcElBUBYFoD8CeAUAYBtB\
SAOAXAiAXASAYAfAEBFB8A9BMA+FpAvKaAkAIAvAGAfBbCpBcA6C9BcBUAEBkHEDOAwAXAdA2A+AEA2CbHwEUDZBdALBDA5EKBjAEFbAwFjAwBAEmAFAuBVA\
SB7CJAGCzALC4BdDICDA8B7DPAGCRB6CNAIAEFhCLEcCWAoCPATBPA0AMACFHAQGQANGtBUAoAoCKAvAMAEACAbALAKBJBRB0AlAgA0BEBZCLAVADAtBfDxF\
3A2AKBbBOBQI3AVAICMCDAFA8AbCkBKA7BfASAOANALAVA7BRAwAOACA2AeAOAdG1AkHVA8CYBSBaAiAtACBOBvAIAgAEEdBAArA9AnBlDnCQBDAwBABsAZC\
JCzGhAPAdATAMB5AkE3AlCtASAGAmAXBUADAOAXAaAGAGAOA1BDAfC3AICPARATBABFBkIZAFAMB+A5ALATAzBUCDCTATB1C0AIAXC1AHEvBYAMAIA1AGAZA\
2AkAnBhBnBDAdEpAvCJCICkAtAqAeB3BnAVAZAMAHAIADAFAMAEAIAiCuAOAmBODmHIE9AOBcAFAIBEADAcBCALCMA+BsAeA/EBAnB5F1CGAjFKACAGA0CeI\
lG7DhAvAEBDBrAOAwBOJTBlAgB8CZAoBHALBzAQAIAIAYAkAIAlAaARAPAxASAKByBDFVAEATChAPAtHEA1AKBIB0AlAVAMCrFIAzC0JPAOBAAYAHAlAOADA\
LAWByAcAOAEA+EvDwGUAoDxA3BKARAKBIBuGyFIA0G/APBGBIC6AOAiBKCUAwEgDgGGAZAUADAtAnAMAlACAXAhAjAIBaAsAEAEAXPzCiBYAPBXAGAGBLG1E\
cAQCIJHBBAGAGAxAZAJBPH2CUALBlAgD7CqAyATAIB2AUAUBJArACBYGSAUBYAwAgFdC5CJAMAHAsBXAgICBZDcBsBkBjCMCtAZAZAqAYAXAKA8AxA4BOFnA\
kA8AdBDEeBUAwCvBNAYAdAEAIASAMEHHdBIAIAnBdAEF/AjADAtAfATAcANA3ANAlCMAOAYAkAnA0AgEkAlAMCEAIAjBZAoD4AKANATAYBGB+DLEiA5DvCFA\
PAQB1AgBfCpEFASB0AjA2FHFNC0BAEUBuAVA2CCAFAjACAZANAzAwEJC0AFAoBAAgAvCdCJB6EsDdCbAoBwDYAcAZCDFjBaA9BXA2AwANAzB2CjG9CnBBA8F\
KAOA3ARADAjAVAxAMA/AkAgA9AGClBZDUALAoAQAlAgAHAlCQBQD/DqAOANCUBmA2DsAjBpBLB5BEA8A8B5GeAPAEAXArA8AlECFsAgAdENAMAYAMAEBhCeA\
CBdCjCOAGASIvApAUD9BqAIA8BrAUCaATAFAyAoBmBKAiFHBsApAjANAkAkCAAwFcAOBQA5A/A+ApAZARAKBJASAWDdCZCsAwAvCBBVBYA/AdBrCzAxAQAnA\
xARAdAUAOAQAEFDDcAZALAFAUAvAEAQB5AMEUBqA3AoAOA3AeBlDiB1CAAkAIC0A4AnAYCqEjB/AUAeACAFAoAFA9A6AdAGARDbDtCQBAGMBmCAAGAaAlAEB\
KARAWCIASAeCnBwBVBABrAZBrHBC/AOAcA/BmAXBBFdA1BQCAAQAMAXBBAgBICLDKA1AeAiAWAsCJAhBOAGAYGpBoCdAECfGPAEAdBxAKAQA/AiAOCSGIARC\
nBZFDDEAHBiAKAkCwGSA0A/AlBQBjE8CHBmAHB/AKB/A7AEAMBdGkFMAGEUA/AtApAVAGAiAeAXAmB4HVAkAEBpBnG+A7BEA7ElAUAHBsAcEBBDBZBTBMApC\
nA2ArA0BsAwAzBNBjBvAYChGNEAB3BDAtBfA6BfBMAFAQAsAGAKAhA+AxAQAfBMD4CRE/ErA2ArAlAJBFAhANACBxArDFGhBUAcFfAdAjBHAyCYBGCkACHkA\
YAYJEBqAaB5AGAEAMCzBEBhBAHFE9EpCOAGAmAoATBBAmHNBEAgAlA0BsD/CBAiAWBRALAHAGAHA2AJAjCWKcAMExAsBWALACAEAqBWAnANADAGAXAEAUA0A\
kAgAcAtA/ADAICwBZAPB1CsAnApAsA7EKATAnC1AeABBkADAVBRAEBWGeCcBQCYBZBoB+BLB6ASAXAKAGACAsAIATAsBVBAAGDqAIChAUBYFZBQBKDdANAeA\
PAFBMAFAsAPAlAxA9JOBTA4AkBEBmB3BPC1AuBcAqAYAtEPAEC3ARAECUA0CYDXDjAzARASAlAmBDAyAUAlAWARAXE9AgErCgBSEmCzADBnAoAjAjHKArAdA\
IA/BIAEARA/CACwC5BlA/AcDjAEBICsCNAoAYBLK3AdANAgANAnA+AJAGAHCAD8D8A8BIA8AvEMDRCTATAdAVBgBAHUALCcAdALBoDSFAAkApAUAXARA2BVB\
GCcDhDcA4BXBsBGBbBiBmBMBpATBGAGAGATAYEmAdCACbBNCcAIBBAmGoAcAOAoA7AaAaBUEEDLAhAEAIAfBEA9JmAeAZAoAaCaByGMAUCBAQAsA3AcAYDbE\
FAPAGAGAFAbA7ApAxApAbBwGRBTCACgBOBKB8B1A2AXAvAIAQAWBuA9A3BbAsBwCNAsAsAMAoArA4AoIDAGCsANAlL1AEAlAcElEaA6ADAoBOBEA2AGACAOA\
IALCuAYG4CFChACFZA9ByAfAJAHBgA5HpAsEXDfAjAfBCB/A1AYBCBUBDC4DIChBHBYFbDcAEAEAnAMApBXAJBoJqAIAbAUBxC1AKB+ClA7AgAWAtAlAgAZA\
OAUI7AsCtHLBRCEADAGBFAkAGAYAoFsDIADBcAYBMA9AEA5AcAOAaBKAcBLAhBJCsAHBSAaACARAQAWAeAlKQAQAIAwB4CeCEAkAxAgA9ACAUADADAbBFAJA\
JBbAOAKAOAGAbGpCTAJBcBYAMEkBNCdA6BbBVAEAIA1JqAZA4APHlBEBFA/A7AVAGBYAGAEI8AMA/AsEQF8AxBDCYADE9AwD9AIEdASBEE8BQAEAIBUBbAGA\
dCKFJAEE0AUBJB0BqA3AlAGALBUACASAtALADA6BAAkAPAGAwAFNCAQC/BoCzAXA9AHFFCYFQAwAxAEAbA9DFCLByBpAgA8ApAMApAnAQAfCQH9AIAUCNDyD\
2D9AIAKABBWDdAYArFJDDCHERBQAEANAdAOAjAPAFAYA4DhD5BAA3BsBREWDqArDFBQAGAMGaCkAzAVBjA1";
        var A2 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/", k = 0;
        for (var i = 0; i < s.length; i += 2) {
          k += A2.indexOf(s[i]) << 6 | A2.indexOf(s[i + 1]);
          FIX.set(k >> 1, k & 1 ? 1 : -1);
        }
      })();
      PI64_M = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("0xc90fdaa22168c235"), Wmp8BigInt.BigInt("66"));
      R3 = new Float64Array(2);
      SC2 = new Float64Array(4);
      PI66X4 = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("0x3243f6a8885a308d3"), Wmp8BigInt.BigInt("2"));
      PI64_2_62 = Wmp8BigInt.leftShift(Wmp8BigInt.BigInt("0xc90fdaa22168c235"), Wmp8BigInt.BigInt("65"));
      E = new Float64Array(2);
    }
  });

  // upstream/visualizers/src/battery/warps.ts
  function u() {
    return fround(A.rand() / fround(32767));
  }
  function u87() {
    return A.rand() * C32767;
  }
  function isX87(s) {
    var b = s.build;
    return b !== void 0 && b !== 12 && b !== 11;
  }
  function is11(s) {
    return s.build === 11;
  }
  function u11(k) {
    return fround(A.rand() / 32767 * k);
  }
  function sin11(x) {
    sinExt32(x, E11);
    return E11;
  }
  function cos11(x) {
    cosExt32(x, E11);
    return E11;
  }
  function sinExt32d(x) {
    sinExt32(x, E11);
    return E11[0] + E11[1];
  }
  function fromPolar11(sh, p, th, r) {
    sinExt32(th, E11);
    var yo = trunc(mulExt(r, E11[0], E11[1]));
    cosExt32(th, E11);
    var xo = trunc(mulExt(r, E11[0], E11[1]));
    p.y = sh.hmcy - yo;
    p.x = sh.wmcx - xo;
  }
  function divExt(hi, lo, d) {
    var q = hi / d;
    return q + (A.fma(-q, d, hi) + lo) / d;
  }
  function atan87(dy, dx) {
    atan2_87(dy, dx, AT);
    return AT[0] + AT[1];
  }
  function sinExt(x) {
    sincos87(x, EX);
    return EX;
  }
  function addExt(ah, al, bh, bl) {
    var s = ah + bh, bb = s - ah, e = ah - (s - bb) + (bh - bb);
    return s + (e + al + bl);
  }
  function fromPolar87(sh, p, th, r) {
    sincos87(th, EX);
    var yo = trunc(mulExt(r, EX[0], EX[1])), xo = trunc(mulExt(r, EX[2], EX[3]));
    p.y = sh.hmcy - yo;
    p.x = sh.wmcx - xo;
  }
  function trig11(mode, x, th0) {
    if (mode < 0 || mode > 2)
      return 0;
    var e = mode === 1 || mode === 2 && x % 2 !== 0 ? sin11(th0) : cos11(th0);
    return divExt(e[0], e[1], HALFPI_157);
  }
  function trig87(mode, x, th0) {
    if (mode < 0 || mode > 2)
      return 0;
    sincos87(th0, EY);
    var useSin = mode === 1 || mode === 2 && x % 2 !== 0;
    return useSin ? mulExt(INV_157, EY[0], EY[1]) : mulExt(INV_157, EY[2], EY[3]);
  }
  var __extends2, fround, trunc, sin3, cos3, sqrt2, sincos, SC3, atan22, PI_F2, PI_314, TAU_628, HALFPI_157, TINY, f0_05,
  f0_1, f0_2, f0_4, f0_6, f0_8, C32767, INV_157, THIRD, TAU_F, EX, EY, AT, E11, Shift, CRingSpinShift, CStretchShift, CShiitake,
  CStarburstShift, CSinShimmerShift, CTrigShift, CThingusShift, CTileShift, CTwirlocity, CLinearShift, CSwirlShift, CZoomShift,
  CTrigStretchShift, CEdgeFalloffShift, ORDER, BatteryWarps;
  var init_warps = __esm({
    "upstream/visualizers/src/battery/warps.ts": function() {
      init_ns();
      init_rand();
      init_x872();
      init_msvcrt();
      __extends2 = /* @__PURE__ */ (function() {
        var extendStatics = function(d, b) {
          extendStatics = Object.setPrototypeOf || { __proto__: [] } instanceof Array && function(d2, b2) {
            d2.__proto__ = b2;
          } || function(d2, b2) {
            for (var p in b2) if (Object.prototype.hasOwnProperty.call(b2, p)) d2[p] = b2[p];
          };
          return extendStatics(d, b);
        };
        return function(d, b) {
          if (typeof b !== "function" && b !== null)
            throw new TypeError("Class extends value " + String(b) + " is not a constructor or null");
          extendStatics(d, b);
          function __() {
            this.constructor = d;
          }
          d.prototype = b === null ? Object.create(b) : (__.prototype = b.prototype, new __());
        };
      })();
      fround = Math.fround;
      trunc = Math.trunc;
      sin3 = A.sin || Math.sin;
      cos3 = A.cos || Math.cos;
      sqrt2 = Math.sqrt;
      sincos = A.sincos;
      SC3 = new Float64Array(2);
      atan22 = A.atan2 || Math.atan2;
      PI_F2 = 3.1415927410125732;
      PI_314 = 3.14;
      TAU_628 = 6.28;
      HALFPI_157 = 1.57;
      TINY = 9999999747378752e-20;
      f0_05 = fround(0.05);
      f0_1 = fround(0.1);
      f0_2 = fround(0.2);
      f0_4 = fround(0.4);
      f0_6 = fround(0.6);
      f0_8 = fround(0.8);
      C32767 = fround(1 / 32767);
      INV_157 = 0.6369426751592356;
      THIRD = 0.3333333333333333;
      TAU_F = 6.2831854820251465;
      EX = new Float64Array(4);
      EY = new Float64Array(4);
      AT = new Float64Array(2);
      E11 = new Float64Array(2);
      Shift = (function() {
        function Shift2() {
          this.build = 12;
          this.dbl0 = 0;
          this.dbl1 = 0;
          this.dbl2 = 0;
          this.dbl3 = 0;
          this.dbl4 = 0;
          this.dbl5 = 0;
          this.dbl6 = 0;
          this.dbl7 = 0;
          this.identityRecovery = true;
          this.compatMask = 0;
          this.w = 0;
          this.h = 0;
          this.cx = 0;
          this.cy = 0;
          this.wmcx = 0;
          this.hmcy = 0;
          this.halfW = 0;
          this.halfH = 0;
          this.setSize(384, 288);
        }
        Shift2.prototype.setSize = function(w, h) {
          this.w = w;
          this.h = h;
          this.cx = w >> 1;
          this.cy = h >> 1;
          this.wmcx = w - this.cx;
          this.hmcy = h - this.cy;
          this.halfW = w >> 1;
          this.halfH = h >> 1;
          this.derive();
          return this;
        };
        Shift2.prototype.setParams = function(a) {
          for (var i = 0; i < 8; i++)
            this["dbl" + i] = i < a.length ? +a[i] : 0;
          this.derive();
          return this;
        };
        Shift2.prototype.randomize = function() {
          this.derive();
          return this;
        };
        Shift2.prototype.derive = function() {
        };
        Shift2.prototype.mapPoint = function(p) {
          var x = p.x, y = p.y;
          this.warp(p);
          if (p.x < 0 || p.x >= this.w)
            p.x = this.identityRecovery ? x : 0;
          if (p.y < 0 || p.y >= this.h)
            p.y = this.identityRecovery ? y : 0;
          return p;
        };
        return Shift2;
      })();
      CRingSpinShift = (function(_super) {
        __extends2(CRingSpinShift2, _super);
        function CRingSpinShift2() {
          var _this = _super.call(this) || this;
          _this.identityRecovery = false;
          return _this;
        }
        CRingSpinShift2.prototype.derive = function() {
          var ring = this.halfH * this.dbl1;
          this._ring = ring === 0 ? TINY : ring;
        };
        CRingSpinShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.8);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.8;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = fround(u() * 0.8);
          this.derive();
          return this;
        };
        CRingSpinShift2.prototype.warp87 = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y, th0 = atan87(dy, dx), r = sqrt2(dy * dy + dx * dx);
          var ring = this.halfH * this.dbl1, q, m, r2;
          if (this.build === 8) {
            q = trunc(r / ring);
            m = r - q * ring;
            r2 = r - m / ring * m;
          } else {
            if (ring === 0)
              ring = TINY;
            var inv = 1 / ring;
            q = trunc(inv * r);
            m = r - q * ring;
            r2 = r - inv * m * m;
          }
          fromPolar87(this, p, th0 + this.dbl0, r2);
        };
        CRingSpinShift2.prototype.warp = function(p) {
          if (isX87(this)) {
            this.warp87(p);
            return;
          }
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), r1 = sqrt2(dy1 * dy1 + dx1 * dx1);
            var g1 = this._ring, m1 = r1 - trunc(r1 / g1) * g1;
            fromPolar11(this, p, this.dbl0 + th1, r1 - m1 / g1 * m1);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var th = atan22(dy, dx) + this.dbl0;
          var r = sqrt2(dy * dy + dx * dx);
          var ring = this._ring;
          var m = r - trunc(r / ring) * ring;
          var r2 = r - m / ring * m;
          sincos(th, SC3);
          p.y = this.h - trunc(SC3[0] * r2) - this.cy;
          p.x = this.wmcx - trunc(SC3[1] * r2);
        };
        return CRingSpinShift2;
      })(Shift);
      CStretchShift = (function(_super) {
        __extends2(CStretchShift2, _super);
        function CStretchShift2() {
          var _this = _super.call(this) || this;
          _this.identityRecovery = false;
          return _this;
        }
        CStretchShift2.prototype.derive = function() {
          this._A = trunc(this.h * this.dbl1);
          this._wok = this.w >= 2;
        };
        CStretchShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.3);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.3;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = fround(u() * 0.3);
          this.derive();
          return this;
        };
        CStretchShift2.prototype.warp = function(p) {
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), r1 = sqrt2(dy1 * dy1 + dx1 * dx1);
            var rn1 = this._wok ? r1 / this.halfW : 0;
            fromPolar11(this, p, rn1 * this.dbl0 + th1, r1 - rn1 * rn1 * rn1 * this._A);
            return;
          }
          if (isX87(this)) {
            var dx8 = this.cx - p.x, dy8 = this.cy - p.y, th8 = atan87(dy8, dx8), r8 = sqrt2(dy8 * dy8 + dx8 * dx8);
            var rn8 = this._wok ? r8 / this.halfW : 0, A8 = this._A;
            fromPolar87(this, p, rn8 * this.dbl0 + th8, r8 - A8 * rn8 * rn8 * rn8);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var a0 = atan22(dy, dx);
          var r = sqrt2(dx * dx + dy * dy);
          var rn = this._wok ? r / this.halfW : 0;
          var r2 = r - rn * rn * rn * this._A;
          var th = a0 + rn * this.dbl0;
          sincos(th, SC3);
          p.y = this.h - trunc(SC3[0] * r2) - this.cy;
          p.x = this.wmcx - trunc(SC3[1] * r2);
        };
        return CStretchShift2;
      })(Shift);
      CShiitake = (function(_super) {
        __extends2(CShiitake2, _super);
        function CShiitake2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CShiitake2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(11) - 1;
            var big11 = A.rand() % 100 === 0;
            this.dbl1 = fround(A.rand() / 32767 * (big11 ? 16 : f0_05) * PI_F2);
            this.dbl2 = u11(A.rand() % 100 === 0 ? 8 : f0_05);
            var r11 = A.rand();
            this.dbl3 = 1 + (r11 % 10 === 0 ? A.rand() % 100 : r11 % 10 < 4 ? A.rand() % 5 : A.rand() % 2);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * 11 - 1;
            var big8 = A.rand() % 100 === 0;
            this.dbl1 = u87() * (big8 ? 50.26548385620117 : 0.15707963705062866);
            var wide8 = A.rand() % 100 === 0;
            this.dbl2 = u87() * (wide8 ? 8 : f0_05);
            var r8 = A.rand();
            this.dbl3 = 1 + (r8 % 10 === 0 ? A.rand() % 100 : r8 % 10 < 4 ? A.rand() % 5 : A.rand() % 2);
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * 11) - 1);
          var big = A.rand() % 100 === 0;
          this.dbl1 = fround(fround(u() * (big ? 16 : f0_05)) * PI_F2);
          var wide = A.rand() % 100 === 0;
          this.dbl2 = fround(u() * (wide ? 8 : f0_05));
          var r = A.rand();
          this.dbl3 = 1 + (r % 10 === 0 ? A.rand() % 100 : r % 10 < 4 ? A.rand() % 5 : A.rand() % 2);
          this.derive();
          return this;
        };
        CShiitake2.prototype.warp = function(p) {
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), R1 = this.dbl0 + sqrt2(dy1 * dy1 + dx1 *
            dx1);
            var t1 = this.cy !== 0 ? (R1 + R1) * PI_F2 / this.cy : R1;
            var c1 = cos11(this.dbl3 * t1);
            fromPolar11(this, p, mulExt(this.dbl1, c1[0], c1[1]) + th1 + this.dbl2 * t1, R1);
            return;
          }
          if (isX87(this)) {
            var dx8 = this.cx - p.x, dy8 = this.cy - p.y, th8 = atan87(dy8, dx8), R8 = sqrt2(dy8 * dy8 + dx8 * dx8) + this.
            dbl0;
            var t8 = this.cy !== 0 ? TAU_F * R8 / this.cy : R8;
            var c8 = sinExt(t8 * this.dbl3);
            fromPolar87(this, p, mulExt(this.dbl1, c8[2], c8[3]) + th8 + t8 * this.dbl2, R8);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var a0 = atan22(dy, dx);
          var r = sqrt2(dx * dx + dy * dy);
          var R4 = r + this.dbl0;
          var t = this.cy !== 0 ? (R4 + R4) * PI_F2 / this.cy : R4;
          var th = a0 + this.dbl1 * cos3(t * this.dbl3) + this.dbl2 * t;
          sincos(th, SC3);
          p.y = this.hmcy - trunc(SC3[0] * R4);
          p.x = this.w - trunc(SC3[1] * R4) - this.cx;
        };
        return CShiitake2;
      })(Shift);
      CStarburstShift = (function(_super) {
        __extends2(CStarburstShift2, _super);
        function CStarburstShift2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CStarburstShift2.prototype.derive = function() {
          this._A = trunc(this.h * this.dbl1);
          this._N = trunc(this.dbl2);
          this._sectorW = TAU_628 / this.dbl2;
        };
        CStarburstShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.3);
          } else if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.3;
          } else {
            this.dbl0 = fround(fround(u() * f0_1) - f0_05);
            this.dbl1 = fround(u() * 0.3);
          }
          var m = A.rand() % 40;
          this.dbl2 = m + m % 2;
          this.dbl3 = A.rand() % 2;
          this.derive();
          return this;
        };
        CStarburstShift2.prototype.warp87 = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y, th0 = atan87(dy, dx), r = sqrt2(dy * dy + dx * dx);
          var A0 = this._A, rn = r / this.halfW, g, r2;
          if (this.dbl3 === 0) {
            var s = sinExt(trunc(this.dbl2) * th0);
            g = mulExt(rn, s[0], s[1]);
            r2 = r + A0 * g * g * g;
          } else {
            if (this.dbl2 === 0 && this.build !== 8) {
              this.dbl2 = 1;
              this.derive();
            }
            var sect = trunc(th0 / (TAU_628 / this.dbl2)), d = A0 * rn * rn * rn;
            r2 = sect % 2 !== 0 ? r + d : r - d;
            g = rn;
          }
          fromPolar87(this, p, g * this.dbl0 + th0, r2);
        };
        CStarburstShift2.prototype.warp11 = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y, th0 = atan2_32(dy, dx), r = sqrt2(dy * dy + dx * dx);
          var A0 = this._A, rn = r / this.halfW, g, r2;
          if (this.dbl3 === 0) {
            var s = sin11(trunc(this.dbl2) * th0);
            g = mulExt(rn, s[0], s[1]);
            r2 = r + g * g * g * A0;
          } else {
            if (this.dbl2 === 0) {
              this.dbl2 = 1;
              this.derive();
            }
            var sect = trunc(th0 / (TAU_628 / this.dbl2)), d = rn * rn * rn * A0;
            r2 = sect % 2 !== 0 ? r + d : r - d;
            g = rn;
          }
          fromPolar11(this, p, g * this.dbl0 + th0, r2);
        };
        CStarburstShift2.prototype.warp = function(p) {
          if (isX87(this)) {
            this.warp87(p);
            return;
          }
          if (is11(this)) {
            this.warp11(p);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var a0 = atan22(dy, dx);
          var r = sqrt2(dx * dx + dy * dy);
          var rn = r / this.halfW;
          var g, r2;
          if (this.dbl3 === 0) {
            g = rn * sin3(this._N * a0);
            r2 = r + g * g * g * this._A;
          } else {
            if (this.dbl2 === 0) {
              this.dbl2 = 1;
              this._N = 1;
              this._sectorW = TAU_628;
            }
            var sect = trunc(a0 / this._sectorW);
            var d = rn * rn * rn * this._A;
            r2 = sect & 1 ? r + d : r - d;
            g = rn;
          }
          var th = a0 + g * this.dbl0;
          sincos(th, SC3);
          p.y = this.hmcy - trunc(SC3[0] * r2);
          p.x = this.wmcx - trunc(SC3[1] * r2);
        };
        return CStarburstShift2;
      })(Shift);
      CSinShimmerShift = (function(_super) {
        __extends2(CSinShimmerShift2, _super);
        function CSinShimmerShift2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CSinShimmerShift2.prototype.derive = function() {
          this._mode = trunc(this.dbl2);
        };
        CSinShimmerShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(10) - 5;
            var t11 = A.rand() / 32767;
            this.dbl1 = fround(t11 + t11);
            this.dbl2 = A.rand() % 2;
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * 10 - 5;
            var t8 = u87();
            this.dbl1 = t8 + t8;
            this.dbl2 = A.rand() % 2;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * 10) - 5);
          var t = u();
          this.dbl1 = fround(t + t);
          this.dbl2 = A.rand() % 2;
          this.derive();
          return this;
        };
        CSinShimmerShift2.prototype.warp = function(p) {
          var x = p.x, y = p.y, f2 = this.dbl1;
          if (is11(this)) {
            var s1, e1;
            if (this._mode === 0) {
              s1 = sinExt32d(x * f2);
              e1 = sin11(f2 * y);
              p.y = trunc(y - (e1[0] + (e1[1] + s1)) * this.dbl0);
            } else if (this._mode === 1) {
              s1 = sinExt32d(y * f2);
              e1 = sin11(f2 * x);
              p.x = trunc(x - (e1[0] + (e1[1] + s1)) * this.dbl0);
            }
            return;
          }
          if (isX87(this)) {
            var a, b, ah, al;
            if (this._mode === 0) {
              a = sinExt(x * f2);
              ah = a[0];
              al = a[1];
              b = sinExt(y * f2);
              p.y = trunc(y - addExt(ah, al, b[0], b[1]) * this.dbl0);
            } else if (this._mode === 1) {
              a = sinExt(y * f2);
              ah = a[0];
              al = a[1];
              b = sinExt(x * f2);
              p.x = trunc(x - addExt(ah, al, b[0], b[1]) * this.dbl0);
            }
            return;
          }
          if (this._mode === 0) {
            p.y = trunc(y - this.dbl0 * (sin3(x * f2) + sin3(y * f2)));
          } else if (this._mode === 1) {
            p.x = trunc(x - this.dbl0 * (sin3(y * f2) + sin3(x * f2)));
          }
        };
        return CSinShimmerShift2;
      })(Shift);
      CTrigShift = (function(_super) {
        __extends2(CTrigShift2, _super);
        function CTrigShift2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CTrigShift2.prototype.derive = function() {
          var D3 = 0.5 * sqrt2(this.w * this.w + this.h * this.h);
          this._D = D3 === 0 ? TINY : D3;
          this._mode = trunc(this.dbl2);
          this._wd2 = this.w * this.dbl1;
        };
        CTrigShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.1) - f0_05;
            this.dbl2 = A.rand() % 3;
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.1 - f0_05;
            this.dbl2 = A.rand() % 3;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = fround(fround(u() * 0.1) - f0_05);
          this.dbl2 = A.rand() % 3;
          this.derive();
          return this;
        };
        CTrigShift2.prototype.warp = function(p) {
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), r1 = sqrt2(dy1 * dy1 + dx1 * dx1);
            fromPolar11(this, p, this.dbl0 + th1, r1 - this._wd2 * (r1 / this._D) * trig11(this._mode, p.x, th1));
            return;
          }
          if (isX87(this)) {
            var dx8 = this.cx - p.x, dy8 = this.cy - p.y, th8 = atan87(dy8, dx8), r8 = sqrt2(dy8 * dy8 + dx8 * dx8);
            var T8 = trig87(this._mode, p.x, th8);
            fromPolar87(this, p, th8 + this.dbl0, r8 - this._wd2 * (r8 / this._D) * T8);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var a0 = atan22(dy, dx);
          var r = sqrt2(dx * dx + dy * dy);
          var m = this._mode, T3 = 0;
          if (m === 0)
            T3 = cos3(a0) / HALFPI_157;
          else if (m === 1)
            T3 = sin3(a0) / HALFPI_157;
          else if (m === 2)
            T3 = (p.x & 1 ? sin3(a0) : cos3(a0)) / HALFPI_157;
          var r2 = r - this._wd2 * (r / this._D) * T3;
          var th = a0 + this.dbl0;
          sincos(th, SC3);
          p.y = this.hmcy - trunc(SC3[0] * r2);
          p.x = this.wmcx - trunc(SC3[1] * r2);
        };
        return CTrigShift2;
      })(Shift);
      CThingusShift = (function(_super) {
        __extends2(CThingusShift2, _super);
        function CThingusShift2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CThingusShift2.prototype.derive = function() {
          this._qn = this.w >> 2;
          this._qd = (this.w >> 1) + (this.w >> 2);
          this._wd2 = this.w * this.dbl1;
        };
        CThingusShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_8) - f0_4;
            this.dbl1 = u11(f0_2);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_8 - f0_4;
            this.dbl1 = u87() * f0_2;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_8) - f0_4);
          this.dbl1 = fround(u() * f0_2);
          this.derive();
          return this;
        };
        CThingusShift2.prototype.warp = function(p) {
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), r1 = sqrt2(dy1 * dy1 + dx1 * dx1);
            var q1 = (this._qn - r1) / this._qd;
            fromPolar11(this, p, q1 * this.dbl0 + th1, this._wd2 * q1 + r1);
            return;
          }
          if (isX87(this)) {
            var dx8 = this.cx - p.x, dy8 = this.cy - p.y, th8 = atan87(dy8, dx8), r8 = sqrt2(dy8 * dy8 + dx8 * dx8);
            var q8 = (this._qn - r8) / this._qd;
            fromPolar87(this, p, q8 * this.dbl0 + th8, this._wd2 * q8 + r8);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var r = sqrt2(dx * dx + dy * dy);
          var q = (this._qn - r) / this._qd;
          var r2 = this._wd2 * q + r;
          var a0 = atan22(dy, dx);
          var th = a0 + q * this.dbl0;
          sincos(th, SC3);
          p.y = this.hmcy - trunc(SC3[0] * r2);
          p.x = this.w - trunc(SC3[1] * r2) - this.cx;
        };
        return CThingusShift2;
      })(Shift);
      CTileShift = (function(_super) {
        __extends2(CTileShift2, _super);
        function CTileShift2() {
          var _this = _super.call(this) || this;
          _this.compatMask = 1;
          return _this;
        }
        CTileShift2.prototype.derive = function() {
          var P3 = this.h * this.dbl0;
          this._P = P3 === 0 ? TINY : P3;
        };
        CTileShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(0.2);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * 0.2;
            this.derive();
            return this;
          }
          this.dbl0 = fround(u() * 0.2);
          this.derive();
          return this;
        };
        CTileShift2.prototype.warp87 = function(p) {
          var P3 = this.h * this.dbl0, v, m, t;
          if (this.build === 8) {
            v = p.y;
            m = v - trunc(v / P3) * P3;
            t = m / P3;
            p.y = v - trunc(t * t * t * m);
            v = p.x;
            m = v - trunc(v / P3) * P3;
            t = m / P3;
            p.x = v - trunc(t * t * t * m);
            return;
          }
          if (P3 === 0)
            P3 = TINY;
          var inv = 1 / P3;
          v = p.y;
          m = v - trunc(inv * v) * P3;
          t = inv * m;
          p.y = v - trunc(t * t * t * m);
          v = p.x;
          m = v - trunc(inv * v) * P3;
          t = inv * m;
          p.x = v - trunc(t * t * t * m);
        };
        CTileShift2.prototype.warp = function(p) {
          if (isX87(this)) {
            this.warp87(p);
            return;
          }
          var P3 = this._P, v, m, t;
          v = p.y;
          m = v - trunc(v / P3) * P3;
          t = m / P3;
          p.y = v - trunc(t * t * t * m);
          v = p.x;
          m = v - trunc(v / P3) * P3;
          t = m / P3;
          p.x = v - trunc(t * t * t * m);
        };
        return CTileShift2;
      })(Shift);
      CTwirlocity = (function(_super) {
        __extends2(CTwirlocity2, _super);
        function CTwirlocity2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CTwirlocity2.prototype.derive = function() {
          this._hy = fround(fround(this.h) * fround(0.5));
          this._inward = this.dbl2 !== 0;
        };
        CTwirlocity2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = A.rand() % 50 + 1;
            this.dbl1 = u11(f0_6);
            this.dbl2 = A.rand() % 10;
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = A.rand() % 50 + 1;
            this.dbl1 = u87() * f0_6;
            this.dbl2 = A.rand() % 10;
            this.derive();
            return this;
          }
          this.dbl0 = A.rand() % 50 + 1;
          this.dbl1 = fround(u() * f0_6);
          this.dbl2 = fround(A.rand() % 10);
          this.derive();
          return this;
        };
        CTwirlocity2.prototype.warp = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var th0 = isX87(this) ? atan87(dy, dx) : is11(this) ? atan2_32(dy, dx) : atan22(dy, dx);
          var r = sqrt2(dy * dy + dx * dx);
          var hy = this._hy, q;
          if (!this._inward)
            q = hy === 0 ? 0 : r / hy;
          else
            q = r === 0 ? 0 : hy / r;
          if (is11(this)) {
            var c1 = cos11(q * PI_F2 * this.dbl0);
            fromPolar11(this, p, mulExt(this.dbl1, c1[0], c1[1]) + th0, r);
            return;
          }
          if (isX87(this)) {
            var c8 = sinExt(q * PI_F2 * this.dbl0);
            fromPolar87(this, p, mulExt(this.dbl1, c8[2], c8[3]) + th0, r);
            return;
          }
          var th = th0 + cos3(q * PI_F2 * this.dbl0) * this.dbl1;
          sincos(th, SC3);
          p.y = this.hmcy - trunc(SC3[0] * r);
          p.x = this.w - trunc(SC3[1] * r) - this.cx;
        };
        return CTwirlocity2;
      })(Shift);
      CLinearShift = (function(_super) {
        __extends2(CLinearShift2, _super);
        function CLinearShift2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        CLinearShift2.prototype.derive = function() {
          this._dx = trunc(this.dbl0);
          this._dy = trunc(this.dbl1);
        };
        CLinearShift2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 6 - 3;
          this.dbl1 = A.rand() % 6 - 3;
          this.derive();
          return this;
        };
        CLinearShift2.prototype.warp = function(p) {
          p.x = p.x + this._dx;
          p.y = p.y + this._dy;
        };
        return CLinearShift2;
      })(Shift);
      CSwirlShift = (function(_super) {
        __extends2(CSwirlShift2, _super);
        function CSwirlShift2() {
          var _this = _super.call(this) || this;
          _this.dither = null;
          return _this;
        }
        CSwirlShift2.prototype.derive = function() {
          var two = this.dbl2 + this.dbl2;
          this._kx = two * PI_314 / this.h;
          this._ky = two * PI_314 / this.w;
        };
        CSwirlShift2.prototype.randomize = function() {
          this.dbl0 = is11(this) ? u11(f0_1) - f0_05 : isX87(this) ? u87() * f0_1 - f0_05 : fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = A.rand() % 20 - 10;
          this.dbl2 = A.rand() % 24 - 12;
          this.derive();
          return this;
        };
        CSwirlShift2.prototype.warp87 = function(p) {
          var x0 = p.x, y0 = p.y, amp = this.dbl1, e;
          e = sinExt(this.dbl2 * TAU_628 / this.h * y0);
          var px = x0 + trunc(mulExt(amp, e[0], e[1]));
          e = sinExt(this.dbl2 * TAU_628 / this.w * x0);
          var py = y0 + trunc(mulExt(amp, e[2], e[3]));
          var dx = this.cx - px, dy = this.cy - py;
          var th = atan87(dy, dx) + this.dbl0, r = sqrt2(dy * dy + dx * dx);
          e = sinExt(th * this.dbl2);
          fromPolar87(this, p, th, r - mulExt(amp, e[0], e[1]));
          var v = this.dither === null ? A.rand() % 4 - 2 : this.dither;
          p.y = y0 < this.cy ? p.y - v : p.y + v;
          p.x = x0 < this.cx ? p.x - v : p.x + v;
        };
        CSwirlShift2.prototype.warp11 = function(p) {
          var x0 = p.x, y0 = p.y, amp = this.dbl1, e;
          e = sin11(this._kx * y0);
          var px = x0 + trunc(mulExt(amp, e[0], e[1]));
          e = cos11(this._ky * x0);
          var py = y0 + trunc(mulExt(amp, e[0], e[1]));
          var dx = this.cx - px, dy = this.cy - py;
          var th = this.dbl0 + atan2_32(dy, dx), r = sqrt2(dy * dy + dx * dx);
          e = sin11(th * this.dbl2);
          fromPolar11(this, p, th, r - mulExt(amp, e[0], e[1]));
          var v = this.dither === null ? A.rand() % 4 - 2 : this.dither;
          p.y = y0 < this.cy ? p.y - v : p.y + v;
          p.x = x0 < this.cx ? p.x - v : p.x + v;
        };
        CSwirlShift2.prototype.warp = function(p) {
          if (isX87(this)) {
            this.warp87(p);
            return;
          }
          if (is11(this)) {
            this.warp11(p);
            return;
          }
          var x0 = p.x, y0 = p.y, amp = this.dbl1;
          var px = x0 + trunc(sin3(this._kx * y0) * amp);
          var py = y0 + trunc(cos3(this._ky * x0) * amp);
          var dx = this.cx - px, dy = this.cy - py;
          var th = atan22(dy, dx) + this.dbl0;
          var r = sqrt2(dy * dy + dx * dx);
          var r2 = r - sin3(th * this.dbl2) * amp;
          sincos(th, SC3);
          var sy = this.h - trunc(SC3[0] * r2) - this.cy;
          var sx = this.wmcx - trunc(SC3[1] * r2);
          var v = this.dither === null ? A.rand() % 4 - 2 : this.dither;
          if (y0 < this.cy)
            sy = sy - v;
          else
            sy = sy + v;
          if (x0 < this.cx)
            sx = sx - v;
          else
            sx = sx + v;
          p.x = sx;
          p.y = sy;
        };
        return CSwirlShift2;
      })(Shift);
      CZoomShift = (function(_super) {
        __extends2(CZoomShift2, _super);
        function CZoomShift2() {
          var _this = _super.call(this) || this;
          _this.identityRecovery = false;
          return _this;
        }
        CZoomShift2.prototype.derive = function() {
          var diag = sqrt2(this.w * this.w + this.h * this.h) * 0.5;
          this._diag = diag === 0 ? TINY : diag;
          this._wd2 = this.w * this.dbl1;
        };
        CZoomShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.2) - f0_1;
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.2 - f0_1;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = fround(fround(u() * 0.2) - f0_1);
          this.derive();
          return this;
        };
        CZoomShift2.prototype.warp = function(p) {
          if (is11(this)) {
            var dx1 = this.cx - p.x, dy1 = this.cy - p.y, th1 = atan2_32(dy1, dx1), r1 = sqrt2(dy1 * dy1 + dx1 * dx1);
            fromPolar11(this, p, this.dbl0 + th1, r1 - this._wd2 * (r1 / this._diag));
            return;
          }
          if (isX87(this)) {
            var dx8 = this.cx - p.x, dy8 = this.cy - p.y, th8 = atan87(dy8, dx8), r8 = sqrt2(dy8 * dy8 + dx8 * dx8);
            fromPolar87(this, p, th8 + this.dbl0, r8 - this._wd2 * (r8 / this._diag));
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var r = sqrt2(dy * dy + dx * dx);
          var r2 = r - this._wd2 * (r / this._diag);
          var th = atan22(dy, dx) + this.dbl0;
          sincos(th, SC3);
          p.x = this.w - trunc(SC3[1] * r2) - this.cx;
          p.y = this.hmcy - trunc(SC3[0] * r2);
        };
        return CZoomShift2;
      })(Shift);
      CTrigStretchShift = (function(_super) {
        __extends2(CTrigStretchShift2, _super);
        function CTrigStretchShift2() {
          var _this = _super.call(this) || this;
          _this.identityRecovery = false;
          return _this;
        }
        CTrigStretchShift2.prototype.derive = function() {
          this._diag = sqrt2(this.w * this.w + this.h * this.h) * 0.5;
          this._mode = trunc(this.dbl2);
          this._A = trunc(this.h * this.dbl3);
          this._wd2 = this.w * this.dbl1;
        };
        CTrigStretchShift2.prototype.randomize = function() {
          if (is11(this)) {
            this.dbl0 = u11(f0_1) - f0_05;
            this.dbl1 = u11(0.1) - f0_05;
            this.dbl2 = A.rand() % 3;
            this.dbl3 = u11(0.3);
            this.derive();
            return this;
          }
          if (isX87(this)) {
            this.dbl0 = u87() * f0_1 - f0_05;
            this.dbl1 = u87() * 0.1 - f0_05;
            this.dbl2 = A.rand() % 3;
            this.dbl3 = u87() * 0.3;
            this.derive();
            return this;
          }
          this.dbl0 = fround(fround(u() * f0_1) - f0_05);
          this.dbl1 = fround(fround(u() * 0.1) - f0_05);
          this.dbl2 = A.rand() % 3;
          this.dbl3 = fround(u() * 0.3);
          this.derive();
          return this;
        };
        CTrigStretchShift2.prototype.warp87 = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y, th0 = atan87(dy, dx), r = sqrt2(dy * dy + dx * dx);
          var g = trig87(this._mode, p.x, th0), thA = th0 + this.dbl0;
          var b = r - this._wd2 * (r / this._diag) * g;
          var q = r / this.halfW, A0 = this._A, a = r - A0 * q * q * q;
          fromPolar87(this, p, (q * this.dbl0 + th0 + (thA + thA)) * THIRD, (b + b + a) * THIRD);
        };
        CTrigStretchShift2.prototype.warp11 = function(p) {
          var dx = this.cx - p.x, dy = this.cy - p.y, th0 = atan2_32(dy, dx), r = sqrt2(dy * dy + dx * dx);
          var g = trig11(this._mode, p.x, th0), thA = this.dbl0 + th0;
          var b = r - this._wd2 * (r / this._diag) * g;
          var q = r / this.halfW, a = r - this._A * (q * q * q);
          fromPolar11(this, p, (q * this.dbl0 + th0 + 2 * thA) / 3, (a + 2 * b) / 3);
        };
        CTrigStretchShift2.prototype.warp = function(p) {
          if (isX87(this)) {
            this.warp87(p);
            return;
          }
          if (is11(this)) {
            this.warp11(p);
            return;
          }
          var dx = this.cx - p.x, dy = this.cy - p.y;
          var th0 = atan22(dy, dx);
          var r = sqrt2(dy * dy + dx * dx);
          var m = this._mode, g = 0;
          if (m === 0)
            g = cos3(th0) / HALFPI_157;
          else if (m === 1)
            g = sin3(th0) / HALFPI_157;
          else if (m === 2)
            g = (p.x & 1 ? sin3(th0) : cos3(th0)) / HALFPI_157;
          var q = r / this.halfW;
          var a = r - this._A * q * q * q;
          var b = r - this._wd2 * (r / this._diag) * g;
          var r2 = (a + b + b) / 3;
          var th = (th0 + this.dbl0 * q + 2 * (th0 + this.dbl0)) / 3;
          sincos(th, SC3);
          p.x = this.w - trunc(SC3[1] * r2) - this.cx;
          p.y = this.h - trunc(SC3[0] * r2) - this.cy;
        };
        return CTrigStretchShift2;
      })(Shift);
      CEdgeFalloffShift = (function(_super) {
        __extends2(CEdgeFalloffShift2, _super);
        function CEdgeFalloffShift2() {
          var _this = _super.call(this) || this;
          _this.identityRecovery = false;
          return _this;
        }
        CEdgeFalloffShift2.prototype.derive = function() {
          this._mode = trunc(this.dbl1);
          this._s = this.dbl0 + 1;
        };
        CEdgeFalloffShift2.prototype.randomize = function() {
          this.dbl0 = is11(this) ? u11(f0_1) : isX87(this) ? u87() * f0_1 : fround(u() * f0_1);
          this.dbl1 = A.rand() % 4;
          this.derive();
          return this;
        };
        CEdgeFalloffShift2.prototype.warp = function(p) {
          var s = this._s, d;
          switch (this._mode) {
            case 0:
              p.x = trunc(s * p.x);
              break;
            case 1:
              p.y = trunc(s * p.y);
              break;
            case 2:
              d = this.w - p.x - 1;
              p.x = p.x - trunc(s * d - d);
              break;
            case 3:
              d = this.h - p.y - 1;
              p.y = p.y - trunc(s * d - d);
              break;
            default:
              break;
          }
        };
        return CEdgeFalloffShift2;
      })(Shift);
      ORDER = [
        CLinearShift,
        CLinearShift,
        CThingusShift,
        CZoomShift,
        CRingSpinShift,
        CStretchShift,
        CTileShift,
        CTrigShift,
        CSinShimmerShift,
        CEdgeFalloffShift,
        CStarburstShift,
        CSwirlShift,
        CTrigStretchShift,
        CTwirlocity,
        CShiitake
      ];
      BatteryWarps = {
        Shift: Shift,
        CRingSpinShift: CRingSpinShift,
        CShiitake: CShiitake,
        CStretchShift: CStretchShift,
        CStarburstShift: CStarburstShift,
        CTrigShift: CTrigShift,
        CThingusShift: CThingusShift,
        CSinShimmerShift: CSinShimmerShift,
        CTileShift: CTileShift,
        CTwirlocity: CTwirlocity,
        CLinearShift: CLinearShift,
        CSwirlShift: CSwirlShift,
        CZoomShift: CZoomShift,
        CTrigStretchShift: CTrigStretchShift,
        CEdgeFalloffShift: CEdgeFalloffShift,
        list: function() {
          return ORDER.slice();
        }
      };
      A.BatteryWarps = BatteryWarps;
    }
  });

  // upstream/visualizers/src/battery/draws.ts
  function arcRoom(n) {
    if (ANG.length >= n)
      return;
    var m = Math.ceil(n);
    ANG = new Float64Array(m);
    ASC = new Float64Array(2 * m);
    RAD = new Float64Array(m);
  }
  function cvt(v) {
    return v > -2147483649 && v < 2147483648 ? Math.trunc(v) : -2147483648;
  }
  function urand(b) {
    var r = A.rand();
    return b === 11 ? r / F32767 : r * INV32767F;
  }
  function add53x(hi, lo, d) {
    if (lo === 0)
      return hi + d;
    var s = hi + d, bb = s - hi;
    return s + (hi - (s - bb) + (d - bb) + lo);
  }
  function twoSumX(a, b, o) {
    var s = a + b, bb = s - a;
    o[0] = s;
    o[1] = a - (s - bb) + (b - bb);
  }
  function twoProdX(a, b, o) {
    var p = a * b, t = 134217729 * a, ah = t - (t - a), al = a - ah, u2 = 134217729 * b, bh = u2 - (u2 - b), bl = b - bh;
    o[0] = p;
    o[1] = ah * bh - p + ah * bl + al * bh + al * bl;
  }
  function mulDDX(ah, al, bh, bl, o) {
    twoProdX(ah, bh, XU);
    twoSumX(XU[0], XU[1] + (ah * bl + al * bh), o);
  }
  function addDDX(ah, al, bh, bl, o) {
    twoSumX(ah, bh, XU);
    twoSumX(XU[0], XU[1] + al + bl, o);
  }
  function round64X(hi, lo, o, k) {
    if (hi === 0) {
      o[k] = 0;
      o[k + 1] = 0;
      return;
    }
    XBITS[0] = hi;
    var e = (XW[1] >>> 20 & 2047) - 1023;
    if (XW[0] === 0 && (XW[1] & 1048575) === 0 && lo < 0 !== hi < 0)
      e--;
    var g = Math.pow(2, e - 63), q = lo / g, n = Math.round(q);
    if (n - q === 0.5 && n & 1)
      n--;
    o[k] = hi;
    o[k + 1] = n * g;
  }
  function sincos87x(xh, xl, out) {
    if (xl === 0) {
      sincos87(xh, out);
      return;
    }
    var k = 0, rh = xh, rl = xl;
    if (Math.abs(xh) > 0.7853981633974483) {
      k = Math.round(xh * 0.6366197723675814);
      twoSumX(xh, -k * PIO2_12, XR);
      twoSumX(XR[0], -k * PIO2_2, XT);
      twoSumX(XT[0], XT[1] + XR[1] + xl, XR);
      rh = XR[0];
      rl = XR[1];
    }
    mulDDX(rh, rl, rh, rl, XT);
    var r2h = XT[0], r2l = XT[1], th = rh, tl = rl, sh = rh, sl = rl, ch = 1, cl = 0, n, d;
    for (n = 1; n < 16; n++) {
      mulDDX(th, tl, r2h, r2l, XT);
      d = -(2 * n) * (2 * n + 1);
      th = XT[0] / d;
      tl = (A.fma(-th, d, XT[0]) + XT[1]) / d;
      addDDX(sh, sl, th, tl, XR);
      sh = XR[0];
      sl = XR[1];
    }
    th = 1;
    tl = 0;
    for (n = 1; n < 16; n++) {
      mulDDX(th, tl, r2h, r2l, XT);
      d = -(2 * n - 1) * (2 * n);
      th = XT[0] / d;
      tl = (A.fma(-th, d, XT[0]) + XT[1]) / d;
      addDDX(ch, cl, th, tl, XR);
      ch = XR[0];
      cl = XR[1];
    }
    var q = (k % 4 + 4) % 4;
    if (q === 0) {
      round64X(sh, sl, out, 0);
      round64X(ch, cl, out, 2);
    } else if (q === 1) {
      round64X(ch, cl, out, 0);
      round64X(-sh, -sl, out, 2);
    } else if (q === 2) {
      round64X(-sh, -sl, out, 0);
      round64X(-ch, -cl, out, 2);
    } else {
      round64X(-ch, -cl, out, 0);
      round64X(sh, sl, out, 2);
    }
  }
  function surfW(ctx) {
    return ctx.sw === void 0 ? ctx.w : ctx.sw;
  }
  function surfH(ctx) {
    return ctx.sh === void 0 ? ctx.h : ctx.sh;
  }
  function Line(buf, pitch, x0, y0, x1, y1, c) {
    var p = pitch * y0 + x0;
    var dy = y1 - y0;
    var sy = dy >= 0 ? pitch : -pitch;
    var ay = dy >= 0 ? dy : -dy;
    var dx = x1 - x0;
    var ax = dx >= 0 ? dx : -dx;
    var sx = (dx >> 31 & ~1) + 1;
    var err = 0, i;
    if (ay < ax) {
      for (i = 0; i <= ax; i++) {
        buf[p] = c;
        err += ay;
        p += sx;
        if (err > ax) {
          err -= ax;
          p += sy;
        }
      }
    } else {
      for (i = 0; i <= ay; i++) {
        buf[p] = c;
        err += ax;
        p += sy;
        if (err > ay) {
          err -= ay;
          p += sx;
        }
      }
    }
  }
  function LineClamped(buf, w, h, x0, y0, x1, y1, c) {
    x0 = x0 < 0 ? 0 : x0 >= w ? w - 1 : x0;
    y0 = y0 < 0 ? 0 : y0 >= h ? h - 1 : y0;
    x1 = x1 < 0 ? 0 : x1 >= w ? w - 1 : x1;
    y1 = y1 < 0 ? 0 : y1 >= h ? h - 1 : y1;
    Line(buf, w, x0, y0, x1, y1, c);
  }
  function border(buf, pitch, w, h, c) {
    Line(buf, pitch, 0, 0, w - 1, 0, c);
    Line(buf, pitch, w - 1, 0, w - 1, h - 1, c);
    Line(buf, pitch, w - 1, h - 1, 0, h - 1, c);
    Line(buf, pitch, 0, h - 1, 0, 0, c);
  }
  function plot(buf, w, h, X, Y, c) {
    if (X >= 0 && Y >= 0 && X < w && Y < h)
      buf[cvt(Y) * w + cvt(X)] = c;
  }
  function Stroke(buf, W5, H, x0, y0, x1, y1, px, py, n, c0, c1, bLine, mode, build) {
    if (n === 0)
      return;
    if (build !== void 0 && build !== 12) {
      strokeX87(buf, W5, H, x0, y0, x1, y1, px, py, n, c0, c1, bLine, mode, build);
      return;
    }
    var a = x0 - px, b = y0 - py, a2 = x1 - px, b2 = y1 - py;
    var col = c0, dCol = (c1 - c0) / n;
    var r0 = Math.sqrt(a * a + b * b);
    var r1 = Math.sqrt(a2 * a2 + b2 * b2);
    var th0 = a !== 0 ? atan23(b, a) : 0;
    var th1 = a2 !== 0 ? atan23(b2, a2) : 0;
    if (th0 < 0)
      th0 += TAU;
    if (th1 < 0)
      th1 += TAU;
    var dth = th1 - th0;
    var wrap;
    if (mode === 1)
      wrap = true;
    else if (mode === 2)
      wrap = false;
    else if (mode === 4)
      wrap = dth < PI_;
    else
      wrap = dth >= PI_;
    if (wrap)
      dth = -(TAU - dth);
    var dAng = dth / n;
    var half = F3(PI_ / F3(2 * F3(n)));
    if (n < 1)
      return;
    var ang = th0, env = 0, prevX = x0, prevY = y0, k;
    CL[0] = col;
    var envSin = (n | 0) === n && n <= 1024 ? strokeEnvelope(n, half) : null;
    arcRoom(n);
    for (k = 0; k < n; k++) {
      ANG[k] = ang;
      ang += dAng;
    }
    sincosN(ANG, n, ASC);
    for (k = 0; k < n; k++) {
      var rr = (envSin ? envSin[k] : sin4(env)) * (r1 - r0) + r0;
      var X = cvt(ASC[2 * k + 1] * rr + px);
      var Y = cvt(ASC[2 * k] * rr + py);
      var c = cvt(CL[0]) & 255;
      if (bLine) {
        prim.LineClamped(buf, W5, H, prevX, prevY, X, Y, c);
        prevX = X;
        prevY = Y;
      } else if (X >= 0 && X < W5 && Y >= 0 && Y < H)
        buf[Y * W5 + X] = c;
      env += half;
      CL[0] += dCol;
    }
  }
  function k0unit(v) {
    return Math.pow(2, Math.floor(Math.log2(Math.abs(v))) - 53);
  }
  function strokeX87(buf, W5, H, x0, y0, x1, y1, px, py, n, c0, c1, bLine, mode, build) {
    var a = x0 - px, b = y0 - py, a2 = x1 - px, b2 = y1 - py;
    var col = c0, dCol = (c1 - c0) / n;
    var r0 = Math.sqrt(a * a + b * b), dr = Math.sqrt(a2 * a2 + b2 * b2) - r0;
    var t0h = 0, t0l = 0, t1h = 0, t1l = 0, w11 = build === 11, atan = w11 ? atan2Ext32 : atan2_87;
    if (a !== 0) {
      atan(b, a, AT2);
      t0h = AT2[0];
      t0l = AT2[1];
    }
    if (w11 && a2 !== 0) {
      t0h += t0l;
      t0l = 0;
    }
    if (a2 !== 0) {
      atan(b2, a2, AT2);
      t1h = AT2[0];
      t1l = AT2[1];
    }
    if (t0h < 0) {
      t0h = add53x(t0h, t0l, TAU);
      t0l = 0;
    }
    if (t1h < 0) {
      t1h = add53x(t1h, t1l, TAU);
      t1l = 0;
    }
    var dth = add53x(t1h, t1l - t0l, -t0h);
    var wrap;
    if (mode === 1)
      wrap = true;
    else if (mode === 2)
      wrap = false;
    else if (mode === 4)
      wrap = dth < PI_;
    else
      wrap = dth >= PI_;
    if (wrap)
      dth = -(TAU - dth);
    var dAng = dth / n, half = PI_ / (n + n);
    if (n < 1)
      return;
    var env = (n | 0) === n && n <= 1024 ? ENV87.get(n) : void 0;
    if (!env) {
      env = new Float64Array(2 * n);
      for (var j = 0, e = 0; j < n; j++) {
        sincos87(e, SC4);
        env[2 * j] = SC4[0];
        env[2 * j + 1] = SC4[1];
        e += half;
      }
      if ((n | 0) === n && n <= 1024)
        ENV87.set(n, env);
    }
    var angH = w11 ? t0h + t0l : t0h, angL = w11 ? 0 : t0l, prevX = x0, prevY = y0;
    for (var k = 0; k < n; k++) {
      var rr = mulExt(dr, env[2 * k], env[2 * k + 1]) + r0;
      sincos87x(angH, angL, SC4);
      var ox = mulExt(rr, SC4[2], SC4[3]), oy = mulExt(rr, SC4[0], SC4[1]);
      if (k === 0 && (a | 0) === a && (b | 0) === b) {
        var fix = w11 ? K0WFIX.get(a * 4096 + b) : K0FIX.get(a * 4096 + b), T3 = w11 ? K0W : K0;
        if (fix !== void 0 && (!w11 || T3[fix + 4] === 2 || a2 === 0)) {
          ox += T3[fix + 2] * k0unit(a);
          oy += T3[fix + 3] * k0unit(b);
        }
      }
      var X = cvt(ox + px);
      var Y = cvt(oy + py);
      var c = cvt(col) & 255;
      if (bLine) {
        prim.LineClamped(buf, W5, H, prevX, prevY, X, Y, c);
        prevX = X;
        prevY = Y;
      } else if (X >= 0 && X < W5 && Y >= 0 && Y < H)
        buf[Y * W5 + X] = c;
      col += dCol;
      if (k === 0)
        angH = build === 8 && bLine || w11 ? t0h + t0l + dAng : add53x(t0h, t0l, dAng);
      else
        angH += dAng;
      angL = 0;
    }
  }
  function strokeEnvelope(n, half) {
    var t = ENVELOPES.get(n);
    if (!t) {
      t = new Float64Array(n);
      for (var k = 0, env = 0; k < n; k++) {
        t[k] = sin4(env);
        env += half;
      }
      ENVELOPES.set(n, t);
    }
    return t;
  }
  var __extends3, D, prim, F3, atan23, sin4, cos4, sincosN, ANG, ASC, RAD, TAU, PI_, INV256, F32767, F0_05, F0_6, F0_09,
  F0_9, F768, F5_6, F0_4, F0_3, F6E_7, PHASE_STEP, INV32767F, INV1530, INV255, SC4, AT2, PIO2_12, PIO2_2, XR, XT, XU, XBITS,
  XW, BatteryDraw, CEdgeGradiant, CCosEdgeGradiant, CWaveEdge, CSpectrumEdge, CEdgeTrace, CCircleWaveform, CJiggyScribble,
  CL, ENV87, K0, K0W, K0FIX, K0WFIX, k0i, ENVELOPES, CGalaxy;
  var init_draws = __esm({
    "upstream/visualizers/src/battery/draws.ts": function() {
      init_ns();
      init_rand();
      init_x872();
      init_msvcrt();
      __extends3 = /* @__PURE__ */ (function() {
        var extendStatics = function(d, b) {
          extendStatics = Object.setPrototypeOf || { __proto__: [] } instanceof Array && function(d2, b2) {
            d2.__proto__ = b2;
          } || function(d2, b2) {
            for (var p in b2) if (Object.prototype.hasOwnProperty.call(b2, p)) d2[p] = b2[p];
          };
          return extendStatics(d, b);
        };
        return function(d, b) {
          if (typeof b !== "function" && b !== null)
            throw new TypeError("Class extends value " + String(b) + " is not a constructor or null");
          extendStatics(d, b);
          function __() {
            this.constructor = d;
          }
          d.prototype = b === null ? Object.create(b) : (__.prototype = b.prototype, new __());
        };
      })();
      D = A.BatteryDraws = A.BatteryDraws || {};
      prim = D.prim = D.prim || {};
      F3 = Math.fround;
      atan23 = A.atan2 || Math.atan2;
      sin4 = A.sin || Math.sin;
      cos4 = A.cos || Math.cos;
      sincosN = A.sincosN;
      ANG = new Float64Array(256);
      ASC = new Float64Array(512);
      RAD = new Float64Array(256);
      TAU = 6.2831854820251465;
      PI_ = 3.1415927410125732;
      INV256 = 390625e-8;
      F32767 = 32767;
      F0_05 = 0.05000000074505806;
      F0_6 = 0.6000000238418579;
      F0_09 = 0.09000000357627869;
      F0_9 = 0.8999999761581421;
      F768 = 768;
      F5_6 = 5.599999904632568;
      F0_4 = 0.4000000059604645;
      F0_3 = 0.30000001192092896;
      F6E_7 = 6000000212225132e-22;
      PHASE_STEP = 0.04908738657832146;
      prim.cvt = cvt;
      INV32767F = 30518509447574615e-21;
      INV1530 = 1 / 1530;
      INV255 = 1 / 255;
      SC4 = new Float64Array(4);
      AT2 = new Float64Array(2);
      PIO2_12 = 1.5707963267341256;
      PIO2_2 = 6077100506303966e-26;
      XR = new Float64Array(2);
      XT = new Float64Array(2);
      XU = new Float64Array(2);
      XBITS = new Float64Array(1);
      XW = new Uint32Array(XBITS.buffer);
      prim.surfW = surfW;
      prim.surfH = surfH;
      prim.Line = Line;
      prim.LineClamped = LineClamped;
      prim.border = border;
      prim.plot = plot;
      BatteryDraw = (function() {
        function BatteryDraw3(mask) {
          this.build = 12;
          this.dbl0 = 0;
          this.dbl1 = 0;
          this.dbl2 = 0;
          this.dbl3 = 0;
          this.dbl4 = 0;
          this.dbl5 = 0;
          this.dbl6 = 0;
          this.dbl7 = 0;
          this.compatMask = mask;
          this.w = 0;
          this.h = 0;
        }
        BatteryDraw3.prototype.setSize = function(w, h) {
          this.w = w;
          this.h = h;
        };
        BatteryDraw3.prototype.randomize = function() {
        };
        BatteryDraw3.prototype.setParams = function(a) {
          for (var i = 0; i < 8; i++)
            if (i < a.length)
              this["dbl" + i] = a[i];
        };
        BatteryDraw3.prototype.draw = function(ctx) {
        };
        return BatteryDraw3;
      })();
      prim.BatteryDraw = BatteryDraw;
      CEdgeGradiant = (function(_super) {
        __extends3(CEdgeGradiant2, _super);
        function CEdgeGradiant2() {
          var _this = _super.call(this, 1) || this;
          _this.v = 0;
          _this.step = 1;
          return _this;
        }
        CEdgeGradiant2.prototype.draw = function(ctx) {
          if (this.v >>> 0 > 255)
            this.step = -this.step;
          this.v = this.v + this.step | 0;
          prim.border(ctx.buf, surfW(ctx), ctx.w, ctx.h, this.v & 255);
        };
        return CEdgeGradiant2;
      })(BatteryDraw);
      CCosEdgeGradiant = (function(_super) {
        __extends3(CCosEdgeGradiant2, _super);
        function CCosEdgeGradiant2() {
          var _this = _super.call(this, 1) || this;
          _this.phase = 0;
          return _this;
        }
        CCosEdgeGradiant2.prototype.randomize = function() {
          var b = this.build;
          if (b === 12)
            this.dbl0 = F3(F3(A.rand() / F32767) * F0_09);
          else if (b === 11)
            this.dbl0 = F3(urand(b) * F0_09);
          else
            this.dbl0 = urand(b) * F0_09;
        };
        CCosEdgeGradiant2.prototype.draw = function(ctx) {
          this.phase += this.dbl0;
          if (this.phase > TAU)
            this.phase = 0;
          var c;
          if (this.build === 12)
            c = cos4(this.phase) * 253 + 1;
          else {
            sincos87(this.phase, SC4);
            c = mulExt(253, SC4[2], SC4[3]) + 1;
          }
          prim.border(ctx.buf, surfW(ctx), ctx.w, ctx.h, cvt(c) & 255);
        };
        return CCosEdgeGradiant2;
      })(BatteryDraw);
      CWaveEdge = (function(_super) {
        __extends3(CWaveEdge2, _super);
        function CWaveEdge2() {
          return _super.call(this, 1) || this;
        }
        CWaveEdge2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 2;
        };
        CWaveEdge2.prototype.draw = function(ctx) {
          var L = ctx.level, spec = this.dbl0 !== 0;
          var ch0 = spec ? L.freq[0] : L.wave[0];
          var ch1 = spec ? L.freq[1] : L.wave[1];
          var b = ctx.buf, pitch = surfW(ctx);
          var xmax = ctx.w - 1, ymax = ctx.h - 1, x, y;
          for (x = 0; x < xmax; x++) {
            b[x] = ch0[x % 1024];
            b[ymax * pitch + x] = ch1[x % 1024];
          }
          for (y = 0; y < ymax; y++) {
            b[y * pitch] = ch0[y & 1023];
            b[y * pitch + xmax] = ch1[y & 1023];
          }
        };
        return CWaveEdge2;
      })(BatteryDraw);
      CSpectrumEdge = (function(_super) {
        __extends3(CSpectrumEdge2, _super);
        function CSpectrumEdge2() {
          var _this = _super.call(this, 1) || this;
          _this.hist = new Int32Array(15);
          _this.idx = 0;
          return _this;
        }
        CSpectrumEdge2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 10;
          this.dbl1 = A.rand() % 10 * 2 + 2;
          this.dbl2 = A.rand() % 11 + 4;
        };
        CSpectrumEdge2.prototype.draw = function(ctx) {
          if (!(this.dbl1 !== 0))
            return;
          if (!(this.dbl2 > 0))
            return;
          if (!(Math.trunc(this.dbl2) < 16))
            return;
          if (!(Math.trunc(this.dbl1) < 1023))
            return;
          var len = Math.trunc(this.dbl2);
          var h = this.hist;
          this.idx = (this.idx + 1) % len;
          h[this.idx] = 0;
          var f0 = ctx.level.freq[0], f1 = ctx.level.freq[1], i = 0;
          if (this.build === 12 || 0 < this.dbl1)
            do {
              h[this.idx] = h[this.idx] + f0[i] + f1[i + 1];
              i += 2;
            } while (i < this.dbl1);
          var sum = 0, k = 0;
          while (k < this.dbl2) {
            sum += h[k] | 0;
            k = k + 1 & 255;
          }
          var v = cvt(sum / (this.dbl2 * this.dbl1)) & 255;
          if (this.dbl0 === 0)
            v = ~v & 255;
          else if (this.dbl0 > 5) {
            v = (this.build === 12 ? cvt(F3(F3(v) * F0_9)) : cvt(v * F0_9)) & 255;
          }
          prim.border(ctx.buf, surfW(ctx), ctx.w, ctx.h, v);
        };
        return CSpectrumEdge2;
      })(BatteryDraw);
      CEdgeTrace = (function(_super) {
        __extends3(CEdgeTrace2, _super);
        function CEdgeTrace2() {
          var _this = _super.call(this, 1) || this;
          _this.dbl0 = 50;
          _this.phase = 0;
          return _this;
        }
        CEdgeTrace2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 30 + 35;
        };
        CEdgeTrace2.prototype.draw = function(ctx) {
          var step = Math.trunc(this.dbl0);
          if (step === 0)
            return;
          var b = ctx.buf, pitch = surfW(ctx);
          var t = (this.phase + 1) % step + 3;
          if (t < 4)
            t = 3;
          this.phase = t;
          var w = ctx.w, h = ctx.h, a;
          for (; t < w - 4; t += step) {
            b[t - 3] = 245;
            b[t - 2] = 255;
            b[t - 1] = 255;
            b[t] = 245;
            b[pitch + t - 2] = 245;
            b[pitch + t - 1] = 245;
          }
          t -= w;
          if (t < 3)
            t += step;
          for (; t < h - 4; t += step) {
            b[(t - 3) * pitch + w - 1] = 245;
            b[(t - 2) * pitch + w - 1] = 255;
            b[(t - 1) * pitch + w - 1] = 255;
            b[t * pitch + w - 1] = 245;
            b[(t - 2) * pitch + w - 2] = 245;
            b[(t - 1) * pitch + w - 2] = 245;
          }
          t -= h;
          if (t < 3)
            t += step;
          for (; t < w - 4; t += step) {
            a = w - t;
            b[(h - 1) * pitch + a - 3] = 245;
            b[(h - 1) * pitch + a - 2] = 255;
            b[(h - 1) * pitch + a - 1] = 255;
            b[(h - 1) * pitch + a] = 245;
            b[(h - 2) * pitch + a - 2] = 245;
            b[(h - 2) * pitch + a - 1] = 245;
          }
          t -= w;
          if (t < 3)
            t += step;
          for (; t < h - 4; t += step) {
            a = h - t;
            b[(a - 3) * pitch] = 245;
            b[(a - 2) * pitch] = 255;
            b[(a - 1) * pitch] = 255;
            b[a * pitch] = 245;
            b[(a - 2) * pitch + 1] = 245;
            b[(a - 1) * pitch + 1] = 245;
          }
        };
        return CEdgeTrace2;
      })(BatteryDraw);
      CCircleWaveform = (function(_super) {
        __extends3(CCircleWaveform2, _super);
        function CCircleWaveform2() {
          var _this = _super.call(this, 2) || this;
          _this.dbl1 = 1;
          _this.baseRadius = 20;
          _this.phase = 0;
          _this._n = -1;
          _this._b = 12;
          _this._cs = new Float64Array(0);
          return _this;
        }
        CCircleWaveform2.prototype.randomize = function() {
          var r1 = A.rand(), r2 = A.rand(), r3 = A.rand();
          this.dbl0 = r3 % 4;
          this.dbl1 = 2 - (r1 % 5 !== 0 ? 1 : 0) + (r2 % 5 === 0 ? 1 : 0);
          if (this.build === 12)
            this.dbl2 = F3(F3(F3(A.rand() / F32767) * F0_6) + F0_05);
          else
            this.dbl2 = urand(this.build) * F0_6 + F0_05;
        };
        CCircleWaveform2.prototype.draw = function(ctx) {
          var L = ctx.level, buf = ctx.buf, sw = surfW(ctx), sh = surfH(ctx), b = this.build, x87 = b !== 12 && b !== 11;
          var H0 = ctx.h;
          var amp = cvt(F3(F3(F3(L.freq[0][0]) * INV256) * F3(H0 >> 1)));
          var w0 = L.wave[0], w1 = L.wave[1];
          var nRings = Math.trunc(this.dbl1);
          var c1 = 0, c2 = 0;
          var p1x = 0, p1y = 0, p2x = 0, p2y = 0;
          for (var ring = 0; ring < nRings; ring++) {
            var cx = ctx.w >> 1, cy = ctx.h >> 1;
            if (Math.trunc(this.dbl1) > 1) {
              var rad = F3(ctx.w >> 3);
              if (b === 12) {
                var aF = F3(F3(F3(TAU / F3(this.dbl1)) * F3(ring)) + this.phase);
                cx += cvt(cos4(aF) * rad);
                cy += cvt(sin4(aF) * rad);
              } else if (b === 11) {
                sincos87(F3(TAU / F3(this.dbl1) * ring + this.phase), SC4);
                cx += cvt(f32Ext(SC4[2], SC4[3]) * rad);
                cy += cvt(f32Ext(SC4[0], SC4[1]) * rad);
              } else {
                sincos87(TAU / this.dbl1 * ring + this.phase, SC4);
                cx += cvt(mulExt(rad, SC4[2], SC4[3]));
                cy += cvt(mulExt(rad, SC4[0], SC4[1]));
              }
            }
            var n;
            if (this.dbl2 > 1) {
              this.dbl2 = 1;
              n = 1024;
            } else {
              n = cvt(this.dbl2 * 1024);
              if (n <= 0)
                continue;
            }
            if (n !== this._n || b !== this._b) {
              var cs = this._cs = new Float64Array((x87 ? 6 : 2) * n);
              for (var j = 0; j < n; j++) {
                if (b === 12) {
                  var aj = F3(F3(j / n) * PI_);
                  cs[2 * j] = cos4(aj);
                  cs[2 * j + 1] = sin4(aj);
                } else if (b === 11) {
                  sincos87(F3(PI_ * (j / n)), SC4);
                  cs[2 * j] = f32Ext(SC4[2], SC4[3]);
                  cs[2 * j + 1] = f32Ext(SC4[0], SC4[1]);
                } else {
                  sincos87(j / n * PI_, SC4);
                  var cD = SC4[2] + SC4[3], sD = SC4[0] + SC4[1], o = 6 * j;
                  if (b === 8) {
                    cs[o] = cD;
                    cs[o + 2] = sD;
                    cs[o + 4] = cD;
                    cs[o + 5] = sD;
                  } else if (b === 9) {
                    cs[o] = SC4[2];
                    cs[o + 1] = SC4[3];
                    cs[o + 2] = sD;
                    cs[o + 4] = cD;
                    cs[o + 5] = sD;
                  } else {
                    cs[o] = SC4[2];
                    cs[o + 1] = SC4[3];
                    cs[o + 2] = SC4[0];
                    cs[o + 3] = SC4[1];
                    cs[o + 4] = F3(cD);
                    cs[o + 5] = F3(sD);
                  }
                }
              }
              this._n = n;
              this._b = b;
            }
            var csT = this._cs;
            for (var i = 0; i < n; i++) {
              var ca = csT[2 * i], sa = csT[2 * i + 1];
              switch (Math.trunc(this.dbl0)) {
                case 0:
                  c1 = 2 * Math.abs(w0[i] - 128) & 255;
                  c2 = 2 * Math.abs(w1[i] - 128) & 255;
                  break;
                case 1:
                  c1 = w0[i];
                  c2 = w1[i];
                  break;
                case 2:
                  c1 = 255;
                  c2 = 255;
                  break;
                case 3: {
                  var tri = b === 12 ? cvt(F3(F3(i / n) * F768)) : cvt((b === 11 ? i / n : F3(i / n)) * F768);
                  var v = tri & 255;
                  if (tri >> 8 & 1)
                    v = ~v & 255;
                  c1 = v;
                  c2 = v;
                  break;
                }
                default:
                  break;
              }
              var r1 = F3(F3(F3(amp) * F3(F3(w0[i]) * INV256)) + F3(this.baseRadius));
              var r2 = F3(F3(F3(amp) * F3(F3(w1[i]) * INV256)) + F3(this.baseRadius));
              var x1, y1, x2, y2;
              if (x87) {
                var o6 = 6 * i;
                x1 = cvt(mulExt(r1, csT[o6], csT[o6 + 1])) + cx;
                y1 = cvt(mulExt(r1, csT[o6 + 2], csT[o6 + 3])) + cy;
                x2 = cvt(csT[o6 + 4] * r2) + cx;
                y2 = cy - cvt(csT[o6 + 5] * r2);
              } else {
                x1 = cvt(ca * r1) + cx;
                y1 = cvt(sa * r1) + cy;
                x2 = cvt(ca * r2) + cx;
                y2 = cy - cvt(sa * r2);
              }
              if (i !== 0)
                prim.LineClamped(buf, sw, sh, p1x, p1y, x1, y1, c1);
              if (i !== 0)
                prim.LineClamped(buf, sw, sh, p2x, p2y, x2, y2, c2);
              p1x = x1;
              p1y = y1;
              p2x = x2;
              p2y = y2;
            }
          }
          this.phase = F3(this.phase + PHASE_STEP);
        };
        return CCircleWaveform2;
      })(BatteryDraw);
      CJiggyScribble = (function(_super) {
        __extends3(CJiggyScribble2, _super);
        function CJiggyScribble2() {
          var _this = _super.call(this, 2) || this;
          _this.phase = 0;
          _this._d2 = NaN;
          _this._d3 = NaN;
          _this._tt = new Float64Array(0);
          _this._x2 = NaN;
          _this._x3 = NaN;
          _this._tx = new Float64Array(0);
          return _this;
        }
        CJiggyScribble2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 100 + 4;
          this.dbl1 = A.rand() % 200 + 40;
          this.dbl2 = A.rand() % 1e3 + 300;
          this.dbl3 = A.rand() % 20 + 1;
          if (this.build === 12)
            this.dbl4 = F3(F3(F3(A.rand() / F32767) * F0_6) + F0_05);
          else
            this.dbl4 = urand(this.build) * F0_6 + F0_05;
          this.dbl5 = A.rand() % 10;
          this.dbl6 = A.rand() % 10;
        };
        CJiggyScribble2.prototype.draw = function(ctx) {
          if (this.build !== 12) {
            this.drawX87(ctx);
            return;
          }
          var lineMode = this.dbl6 === 9;
          var stepA = this.dbl2 === 0 ? 0 : TAU / this.dbl2;
          var f0 = ctx.level.freq[0], f1 = ctx.level.freq[1];
          var Esum = f0[0] + f0[2] + f0[4] + f1[1] + f1[3] + f1[5];
          var radMod = Esum / 1530 * (this.dbl1 - this.dbl0);
          this.phase += this.dbl4;
          if (this.phase > TAU)
            this.phase -= TAU;
          var ph = this.phase;
          var buf = ctx.buf, sw = surfW(ctx), sh = surfH(ctx);
          var cx = sw >> 1, cy = sh >> 1;
          var px = 0, py = 0, ax, ay, r, th;
          if (lineMode) {
            ax = radMod + this.dbl0;
            ay = 0;
            r = Math.sqrt(ax * ax + ay * ay);
            th = atan23(ax, ay) + ph;
            px = cos4(th) * r + cx;
            py = sin4(th) * r + cy;
          }
          var n = Math.trunc(this.dbl2), tt = this._tt;
          if (this.dbl2 !== this._d2 || this.dbl3 !== this._d3) {
            tt = this._tt = new Float64Array(4 * (n > 0 ? n : 0));
            for (var j = 0, t = 0; j < n; j++) {
              tt[4 * j] = cos4(t);
              tt[4 * j + 1] = sin4(t);
              tt[4 * j + 2] = cos4(t * this.dbl3);
              tt[4 * j + 3] = sin4(t * this.dbl3);
              t += stepA;
            }
            this._d2 = this.dbl2;
            this._d3 = this.dbl3;
          }
          arcRoom(n);
          for (var i = 0; i < n; i++) {
            ax = radMod * tt[4 * i] + this.dbl0 * tt[4 * i + 2];
            ay = radMod * tt[4 * i + 1] + this.dbl0 * tt[4 * i + 3];
            RAD[i] = Math.sqrt(ax * ax + ay * ay);
            ANG[i] = atan23(ax, ay) + ph;
          }
          sincosN(ANG, n, ASC);
          for (i = 0; i < n; i++) {
            var X = ASC[2 * i + 1] * RAD[i] + cx;
            var Y = ASC[2 * i] * RAD[i] + cy;
            if (lineMode) {
              prim.LineClamped(buf, sw, sh, cvt(px), cvt(py), cvt(X), cvt(Y), 255);
              px = X;
              py = Y;
            } else {
              prim.plot(buf, sw, sh, X, Y, 255);
            }
          }
        };
        CJiggyScribble2.prototype.drawX87 = function(ctx) {
          var lineMode = this.dbl6 === 9;
          var stepA = this.dbl2 === 0 ? 0 : TAU / this.dbl2;
          var f0 = ctx.level.freq[0], f1 = ctx.level.freq[1];
          var Esum = f0[0] + f0[2] + f0[4] + f1[1] + f1[3] + f1[5], atan = this.build === 11 ? atan2Ext32 : atan2_87;
          var radMod = (this.build === 11 ? Esum / 1530 : Esum * INV1530) * (this.dbl1 - this.dbl0);
          this.phase += this.dbl4;
          if (this.phase > TAU)
            this.phase -= TAU;
          var ph = this.phase, d0 = this.dbl0;
          var buf = ctx.buf, sw = surfW(ctx), sh = surfH(ctx);
          var cx = sw >> 1, cy = sh >> 1;
          var px = 0, py = 0, ax, ay, r, X, Y;
          if (lineMode) {
            ax = d0 + radMod;
            ay = 0;
            r = Math.sqrt(ay * ay + ax * ax);
            atan(ax, ay, AT2);
            sincos87(add53x(AT2[0], AT2[1], ph), SC4);
            px = mulExt(r, SC4[2], SC4[3]) + cx;
            py = mulExt(r, SC4[0], SC4[1]) + cy;
          }
          var n = Math.trunc(this.dbl2), tx = this._tx;
          if (this.dbl2 !== this._x2 || this.dbl3 !== this._x3) {
            tx = this._tx = new Float64Array(8 * (n > 0 ? n : 0));
            for (var j = 0, t = 0; j < n; j++) {
              sincos87(t, SC4);
              tx[8 * j] = SC4[2];
              tx[8 * j + 1] = SC4[3];
              tx[8 * j + 2] = SC4[0];
              tx[8 * j + 3] = SC4[1];
              sincos87(t * this.dbl3, SC4);
              tx[8 * j + 4] = SC4[2];
              tx[8 * j + 5] = SC4[3];
              tx[8 * j + 6] = SC4[0];
              tx[8 * j + 7] = SC4[1];
              t += stepA;
            }
            this._x2 = this.dbl2;
            this._x3 = this.dbl3;
          }
          for (var i = 0, o = 0; i < n; i++, o += 8) {
            ax = mulExt(d0, tx[o + 4], tx[o + 5]) + mulExt(radMod, tx[o], tx[o + 1]);
            ay = mulExt(d0, tx[o + 6], tx[o + 7]) + mulExt(radMod, tx[o + 2], tx[o + 3]);
            r = Math.sqrt(ay * ay + ax * ax);
            atan(ax, ay, AT2);
            sincos87(add53x(AT2[0], AT2[1], ph), SC4);
            X = mulExt(r, SC4[2], SC4[3]) + cx;
            Y = mulExt(r, SC4[0], SC4[1]) + cy;
            if (lineMode) {
              prim.LineClamped(buf, sw, sh, cvt(px), cvt(py), cvt(X), cvt(Y), 255);
              px = X;
              py = Y;
            } else {
              prim.plot(buf, sw, sh, X, Y, 255);
            }
          }
        };
        return CJiggyScribble2;
      })(BatteryDraw);
      CL = new Float64Array(1);
      prim.Stroke = Stroke;
      ENV87 = /* @__PURE__ */ new Map();
      K0 = [
        -497,
        -459,
        6,
        -8,
        -583,
        -448,
        0,
        -2,
        532,
        -398,
        0,
        -2,
        431,
        -390,
        0,
        -2,
        -583,
        -383,
        4,
        -10,
        -350,
        -352,
        -2,
        0,
        140,
        -337,
        0,
        -2,
        491,
        -335,
        0,
        -2,
        535,
        -305,
        0,
        -2,
        274,
        -303,
        -10,
        -10,
        190,
        -291,
        2,
        0,
        -436,
        -288,
        -2,
        0,
        219,
        -270,
        2,
        0,
        -48,
        -267,
        0,
        -2,
        328,
        -254,
        0,
        -2,
        -558,
        -232,
        -2,
        0,
        266,
        -199,
        0,
        -2,
        -175,
        -176,
        -2,
        0,
        -218,
        -144,
        -2,
        0,
        164,
        -127,
        0,
        -2,
        -279,
        -116,
        -2,
        0,
        -109,
        -72,
        -2,
        0,
        -279,
        11,
        0,
        2,
        185,
        14,
        0,
        -2,
        155,
        21,
        0,
        -2,
        -558,
        22,
        0,
        2,
        370,
        28,
        0,
        -2,
        -473,
        30,
        0,
        -2,
        -455,
        30,
        0,
        -2,
        447,
        30,
        0,
        -2,
        477,
        31,
        0,
        -2,
        3,
        36,
        -2,
        0,
        121,
        42,
        0,
        2,
        310,
        42,
        0,
        -2,
        -524,
        45,
        0,
        2,
        175,
        49,
        0,
        -2,
        584,
        49,
        0,
        2,
        -391,
        50,
        0,
        2,
        -1,
        50,
        -1,
        0,
        -539,
        53,
        0,
        2,
        255,
        57,
        0,
        -2,
        -241,
        63,
        0,
        2,
        6,
        72,
        -2,
        0,
        242,
        84,
        0,
        2,
        620,
        84,
        0,
        -2,
        629,
        90,
        0,
        2,
        -283,
        97,
        0,
        2,
        350,
        98,
        0,
        -2,
        166,
        99,
        0,
        -2,
        -2,
        100,
        -1,
        0,
        510,
        114,
        0,
        -2,
        441,
        116,
        0,
        -2,
        380,
        119,
        0,
        2,
        42,
        121,
        -2,
        0,
        317,
        124,
        0,
        -2,
        475,
        125,
        0,
        -2,
        -482,
        126,
        0,
        2,
        -273,
        127,
        0,
        -2,
        7,
        140,
        -2,
        0,
        12,
        144,
        -2,
        0,
        -53,
        158,
        2,
        0,
        521,
        159,
        0,
        -2,
        -203,
        164,
        -2,
        0,
        607,
        165,
        0,
        2,
        484,
        168,
        0,
        2,
        -599,
        173,
        0,
        2,
        123,
        176,
        -2,
        0,
        -202,
        179,
        0,
        -2,
        -13,
        190,
        2,
        0,
        246,
        193,
        -2,
        0,
        247,
        193,
        0,
        -2,
        633,
        193,
        0,
        2,
        -566,
        194,
        0,
        2,
        332,
        198,
        0,
        -2,
        -4,
        200,
        -1,
        0,
        179,
        202,
        -2,
        0,
        342,
        213,
        0,
        2,
        -629,
        221,
        0,
        2,
        285,
        232,
        0,
        2,
        577,
        232,
        0,
        2,
        -474,
        235,
        -2,
        0,
        -213,
        236,
        0,
        2,
        637,
        237,
        0,
        -2,
        84,
        242,
        -2,
        0,
        -332,
        245,
        0,
        2,
        580,
        247,
        0,
        2,
        634,
        248,
        0,
        -2,
        -244,
        251,
        0,
        2,
        -546,
        254,
        0,
        -2,
        -195,
        267,
        -2,
        0,
        14,
        280,
        -2,
        0,
        -171,
        281,
        -2,
        0,
        -1,
        281,
        1,
        0,
        97,
        283,
        -2,
        0,
        24,
        288,
        -2,
        0,
        -211,
        293,
        -2,
        0,
        -503,
        294,
        0,
        -2,
        -501,
        297,
        0,
        2,
        -463,
        314,
        0,
        -2,
        -106,
        316,
        2,
        0,
        -527,
        320,
        0,
        -2,
        -406,
        328,
        -2,
        0,
        504,
        337,
        2,
        0,
        -423,
        339,
        0,
        2,
        -527,
        342,
        0,
        2,
        -213,
        342,
        -2,
        0,
        585,
        343,
        0,
        -2,
        240,
        349,
        2,
        0,
        -396,
        351,
        -2,
        0,
        -391,
        351,
        0,
        2,
        246,
        352,
        -2,
        0,
        407,
        354,
        0,
        -2,
        -404,
        358,
        0,
        -2,
        -26,
        380,
        2,
        0,
        392,
        383,
        0,
        2,
        -505,
        385,
        0,
        -2,
        492,
        386,
        -2,
        0,
        494,
        386,
        0,
        -2,
        444,
        387,
        0,
        2,
        123,
        390,
        -2,
        0,
        -8,
        400,
        -1,
        0,
        7,
        401,
        2,
        0,
        358,
        404,
        -2,
        0,
        621,
        422,
        0,
        -2,
        -426,
        429,
        0,
        -2,
        -461,
        432,
        0,
        2,
        -343,
        432,
        0,
        2,
        -116,
        441,
        -2,
        0,
        -284,
        449,
        2,
        0,
        570,
        464,
        0,
        2,
        608,
        471,
        0,
        2,
        -426,
        472,
        0,
        2,
        500,
        473,
        -2,
        0,
        519,
        474,
        0,
        2
      ];
      K0W = [
        -582,
        -450,
        4,
        -8,
        2,
        -583,
        -448,
        0,
        -2,
        2,
        532,
        -398,
        0,
        -2,
        1,
        431,
        -390,
        0,
        -2,
        2,
        -485,
        -375,
        4,
        -8,
        2,
        -350,
        -352,
        -2,
        0,
        2,
        140,
        -337,
        0,
        -2,
        2,
        491,
        -335,
        0,
        -2,
        2,
        535,
        -305,
        0,
        -2,
        2,
        190,
        -291,
        2,
        0,
        2,
        -436,
        -288,
        -2,
        0,
        2,
        219,
        -270,
        2,
        0,
        2,
        -48,
        -267,
        0,
        -2,
        2,
        328,
        -254,
        0,
        -2,
        2,
        -558,
        -232,
        -2,
        0,
        2,
        266,
        -199,
        0,
        -2,
        1,
        -175,
        -176,
        -2,
        0,
        2,
        -218,
        -144,
        -2,
        0,
        2,
        164,
        -127,
        0,
        -2,
        2,
        -279,
        -116,
        -2,
        0,
        2,
        -109,
        -72,
        -2,
        0,
        2,
        37,
        53,
        0,
        2,
        2,
        74,
        106,
        0,
        2,
        2,
        50,
        191,
        -2,
        0,
        2,
        540,
        199,
        0,
        -2,
        2,
        -184,
        207,
        -2,
        0,
        2,
        148,
        212,
        0,
        2,
        2,
        325,
        236,
        0,
        2,
        2,
        -253,
        264,
        -2,
        0,
        2,
        639,
        265,
        2,
        0,
        2,
        91,
        275,
        2,
        0,
        2,
        -631,
        306,
        0,
        2,
        2,
        -616,
        327,
        0,
        2,
        2,
        383,
        342,
        0,
        2,
        2,
        451,
        363,
        0,
        2,
        2,
        -485,
        375,
        6,
        8,
        2,
        623,
        376,
        2,
        0,
        2,
        100,
        382,
        -2,
        0,
        2,
        597,
        383,
        2,
        0,
        2,
        575,
        397,
        2,
        0,
        2,
        369,
        406,
        2,
        0,
        2,
        -368,
        414,
        -2,
        0,
        2,
        296,
        424,
        0,
        2,
        2,
        289,
        431,
        -2,
        2,
        2,
        325,
        432,
        0,
        2,
        2,
        -582,
        450,
        4,
        10,
        2,
        472,
        462,
        2,
        -2,
        2
      ];
      K0FIX = /* @__PURE__ */ new Map();
      K0WFIX = /* @__PURE__ */ new Map();
      for (k0i = 0; k0i < K0.length; k0i += 4)
        K0FIX.set(K0[k0i] * 4096 + K0[k0i + 1], k0i);
      for (k0i = 0; k0i < K0W.length; k0i += 5)
        K0WFIX.set(K0W[k0i] * 4096 + K0W[k0i + 1], k0i);
      ENVELOPES = /* @__PURE__ */ new Map();
      CGalaxy = (function(_super) {
        __extends3(CGalaxy2, _super);
        function CGalaxy2() {
          var _this = _super.call(this, 2) || this;
          _this.phase = 0;
          _this.centreDX = 0;
          _this.centreDY = 0;
          _this.minX = 0;
          _this.minY = 0;
          _this.maxX = 512;
          _this.maxY = 352;
          _this.marginX = 40;
          _this.marginY = 40;
          _this.posX = 0;
          _this.posY = 0;
          _this.vy = F3(F3(A.rand() / F32767) * F5_6);
          _this.vx = F3(F3(A.rand() / F32767) * F5_6);
          return _this;
        }
        CGalaxy2.prototype.randomize = function() {
          this.dbl0 = A.rand() % 5 + 1;
          var pick = A.rand() % 4;
          this.dbl1 = pick === 0 ? A.rand() % 100 + 9 : A.rand() % 20 + 10;
          var b = this.build, x86 = b !== 12;
          this.dbl2 = this.dbl0 === 0 ? 0.10000000149011612 : x86 ? (urand(b) * F0_4 + F0_05) / this.dbl0 : F3(F3(F3(A.rand() /
          F32767) * F0_4) + F0_05) / this.dbl0;
          this.dbl3 = A.rand() % 56 + 200;
          this.dbl4 = A.rand() % 10;
          this.dbl5 = A.rand() % 150;
          this.dbl6 = x86 ? urand(b) * F6E_7 : F3(F3(A.rand() / F32767) * F6E_7);
          this.dbl7 = x86 ? urand(b) * F0_3 : F3(F3(A.rand() / F32767) * F0_3);
          if (this.dbl5 < 3) {
            var ry = A.rand() % 200, rx = A.rand() % 200;
            this.centreDY = ry;
            this.posY = F3(ry);
            this.centreDX = rx;
            this.posX = F3(rx);
          } else {
            this.centreDX = 0;
            this.centreDY = 0;
            this.posX = 0;
            this.posY = 0;
          }
          if (b === 11) {
            this.vx = F3(urand(b) * F5_6);
            this.vy = F3(urand(b) * F5_6);
          } else if (x86) {
            this.vy = F3(urand(b) * F5_6);
            this.vx = F3(urand(b) * F5_6);
          } else {
            this.vy = F3(F3(A.rand() / F32767) * F5_6);
            this.vx = F3(F3(A.rand() / F32767) * F5_6);
          }
        };
        CGalaxy2.prototype.integrate = function(dt) {
          var vx = this.vx, vy = this.vy, ix, iy;
          if (this.build === 12) {
            this.posX = F3(F3(vx * dt) + this.posX);
            this.posY = F3(F3(vy * dt) + this.posY);
            ix = cvt(this.posX);
            iy = cvt(this.posY);
          } else {
            var x = vx * dt + this.posX;
            this.posX = F3(x);
            this.posY = F3(vy * dt + this.posY);
            ix = cvt(this.build === 11 ? this.posX : x);
            iy = cvt(this.posY);
          }
          this.centreDX = ix;
          this.centreDY = iy;
          if (ix + this.marginX >= this.maxX && vx > 0 || ix <= this.minX && vx < 0)
            this.vx = -vx;
          if (iy <= this.minY && vy < 0 || iy + this.marginY >= this.maxY && vy > 0)
            this.vy = -vy;
        };
        CGalaxy2.prototype.plotStar = function(ctx, ang, r, r2, bright) {
          var buf = ctx.buf, W5 = surfW(ctx), H = surfH(ctx);
          var cx = (ctx.w >> 1) + this.centreDX;
          var cy = (ctx.h >> 1) + this.centreDY;
          var k = 1 - bright, dx1, dy1, dx2, dy2, b = this.build;
          if (b === 11) {
            sincos87(ang, SC4);
            var cD = SC4[2] + SC4[3];
            dx1 = cvt(cD * r);
            dy1 = cvt(mulExt(r, SC4[0], SC4[1]));
            dx2 = cvt(dy1 * k) + cvt(cD * r2);
            dy2 = cvt(mulExt(r2, SC4[0], SC4[1])) - cvt(dx1 * k);
          } else if (b === 12) {
            var ca = cos4(ang), sa = sin4(ang);
            dx1 = cvt(ca * r);
            dy1 = cvt(sa * r);
            dx2 = cvt(ca * r2) + cvt(dy1 * k);
            dy2 = cvt(sa * r2) - cvt(dx1 * k);
          } else {
            sincos87(ang, SC4);
            dx1 = cvt(mulExt(r, SC4[2], SC4[3]));
            dy1 = cvt(mulExt(r, SC4[0], SC4[1]));
            dx2 = cvt(dy1 * k) + cvt(mulExt(r2, SC4[2], SC4[3]));
            dy2 = cvt((SC4[0] + SC4[1]) * r2) - cvt(dx1 * k);
          }
          var n = Math.trunc(this.dbl3);
          var cEnd = Math.trunc(this.dbl3) & 255;
          var line4 = this.dbl4 === 0;
          prim.Stroke(buf, W5, H, cx, cy, cx + dx1, cy + dy1, cx + dx2, cy + dy2, n, 255, cEnd, line4, 0, b);
          prim.Stroke(buf, W5, H, cx, cy, cx - dx1, cy - dy1, cx - dx2, cy - dy2, n, 255, cEnd, line4, 0, b);
        };
        CGalaxy2.prototype.draw = function(ctx) {
          var L = ctx.level, f0 = L.freq[0], f1 = L.freq[1], b = this.build, x87 = b !== 12 && b !== 11;
          var bass = x87 ? (f0[0] + f0[2] + f0[4] + f1[1] + f1[3] + f1[5]) * INV1530 : (f0[0] + f0[2] + f0[4] + f1[1] + f1[3] +
          f1[5]) / 1530;
          if (this.dbl5 < 2 && b !== 12)
            this.driftX86(ctx, bass);
          else if (this.dbl5 < 2) {
            var vx = this.vx, vy = this.vy, pX = this.posX, pY = this.posY;
            var sq = F3(F3(pY * pY) + F3(pX * pX));
            var len = Math.sqrt(F3(F3(vy * vy) + F3(vx * vx)));
            var ux = 0, uy = 0;
            if (len !== 0) {
              ux = vy / len;
              uy = -vx / len;
            }
            this.maxX = surfW(ctx);
            this.maxY = surfH(ctx);
            this.minX = -surfW(ctx);
            this.minY = -surfH(ctx);
            this.vx = F3(F3(ux * bass + (-pX * sq * this.dbl6 - vx * this.dbl7)) + vx);
            this.vy = F3(F3(uy * bass + (-pY * sq * this.dbl6 - vy * this.dbl7)) + vy);
            this.integrate(F0_6);
          }
          this.phase += bass * this.dbl2;
          if (this.phase > TAU)
            this.phase -= TAU;
          var nDecl = Math.trunc(this.dbl0);
          var stepA = nDecl < 1 ? 0.5 : PI_ / nDecl;
          var hS = surfH(ctx);
          var nStars = nDecl > 50 ? 50 : nDecl;
          var w0 = L.wave[0], w1 = L.wave[1];
          for (var k = 0; k < nStars; k++) {
            var e = f0[k] + f0[k + 2] + f0[k + 4] + f1[k + 1] + f1[k + 3] + f1[k + 5];
            if (x87) {
              var rx = e * INV1530 * (hS + this.dbl5);
              this.plotStar(ctx, k * stepA + this.phase, rx, w1[k] * INV255 * rx, w0[k] * INV255);
              continue;
            }
            var r = e / 1530 * (hS + this.dbl5);
            this.plotStar(ctx, k * stepA + this.phase, r, w1[k] / 255 * r, w0[k] / 255);
          }
        };
        CGalaxy2.prototype.driftX86 = function(ctx, bass) {
          var b = this.build, vx = this.vx, vy = this.vy, pX = this.posX, pY = this.posY;
          var sq = pX * pX + pY * pY;
          var len = b === 11 ? F3(Math.sqrt(F3(vx * vx + vy * vy))) : Math.sqrt(vx * vx + vy * vy);
          var accX, accY, ux = 0, uy = 0;
          if (b === 8 || b === 9) {
            accX = -pX * this.dbl6 * sq - vx * this.dbl7;
            accY = -pY * this.dbl6 * sq - vy * this.dbl7;
          } else {
            accX = -pX * sq * this.dbl6 - vx * this.dbl7;
            accY = -pY * sq * this.dbl6 - vy * this.dbl7;
          }
          if (b === 8 || len !== 0) {
            ux = vy / len;
            uy = -vx / len;
          }
          this.maxX = surfW(ctx);
          this.maxY = surfH(ctx);
          this.minX = -surfW(ctx);
          this.minY = -surfH(ctx);
          if (b === 9) {
            this.vx = F3(ux * bass + accX + vx);
            this.vy = F3(uy * bass + accY + vy);
          } else {
            this.vx = F3(F3(ux * bass + accX) + vx);
            this.vy = F3(F3(uy * bass + accY) + vy);
          }
          this.integrate(F0_6);
        };
        return CGalaxy2;
      })(BatteryDraw);
      D.CEdgeTrace = CEdgeTrace;
      D.CEdgeGradiant = CEdgeGradiant;
      D.CCosEdgeGradiant = CCosEdgeGradiant;
      D.CWaveEdge = CWaveEdge;
      D.CSpectrumEdge = CSpectrumEdge;
      D.CCircleWaveform = CCircleWaveform;
      D.CGalaxy = CGalaxy;
      D.CJiggyScribble = CJiggyScribble;
      D.registry = [
        "CEdgeTrace",
        "CEdgeGradiant",
        "CCosEdgeGradiant",
        "CWaveEdge",
        "CSpectrumEdge",
        "CCircleWaveform",
        "CDotPlane",
        "CJDar",
        "CGalaxy",
        "CJiggyScribble"
      ];
      D.list = function() {
        return D.registry.map(function(n) {
          return D[n] || null;
        });
      };
    }
  });

  // upstream/visualizers/src/battery/draws-a.ts
  function m4el(a, b, i, j, o) {
    var r = i * 4, e = (r + j) * 4, k0 = o[e], k1 = o[e + 1], k2 = o[e + 2], k3 = o[e + 3];
    return a[r + k0] * b[k0 * 4 + j] + a[r + k1] * b[k1 * 4 + j] + a[r + k2] * b[k2 * 4 + j] + a[r + k3] * b[k3 * 4 + j];
  }
  function m4mulX(a, b, dst, o) {
    for (var i = 0; i < 4; i++)
      for (var j = 0; j < 4; j++)
        dst[i * 4 + j] = F4(m4el(a, b, i, j, o));
    return dst;
  }
  function chain8(A2, B, C, D3, dst) {
    var i, j;
    for (i = 0; i < 4; i++)
      for (j = 0; j < 4; j++) {
        var v = m4el(A2, B, i, j, ORD8AB);
        AB8[i * 4 + j] = i === 0 ? v : F4(v);
      }
    for (i = 0; i < 4; i++)
      for (j = 0; j < 4; j++) {
        var w = m4el(AB8, C, i, j, ORD8ABC);
        ABC8[i * 4 + j] = i === 0 && j === 3 ? w : F4(w);
      }
    m4mulX(ABC8, D3, dst, ORD8ABCD);
  }
  function norm3X(b, out, x, y, z) {
    var s = x * x + y * y + z * z, len;
    if (b === 11) {
      len = F4(sqrt3(F4(s)));
      if (len > 0) {
        out[0] = F4(x / len);
        out[1] = F4(y / len);
        out[2] = F4(z / len);
      } else {
        out[0] = x;
        out[1] = y;
        out[2] = z;
      }
    } else if (b === 8) {
      len = sqrt3(s);
      out[0] = F4(x / len);
      out[1] = F4(y / len);
      out[2] = F4(z / len);
    } else {
      len = sqrt3(s);
      if (len > 0) {
        var inv = 1 / len;
        out[0] = F4(inv * x);
        out[1] = F4(inv * y);
        out[2] = F4(inv * z);
      } else {
        out[0] = x;
        out[1] = y;
        out[2] = z;
      }
    }
    return out;
  }
  function spinCS(b, a, out) {
    if (b === 11) {
      cosExt32(a, T2);
      out[0] = f32Ext(T2[0], T2[1]);
      sinExt32(a, T2);
      out[1] = f32Ext(T2[0], T2[1]);
      return;
    }
    sincos87(a, T4);
    out[0] = f32Ext(T4[2], T4[3]);
    out[1] = f32Ext(T4[0], T4[1]);
  }
  function m4mul(a, b, dst) {
    for (var i = 0; i < 4; i++) {
      var r = i * 4;
      for (var j = 0; j < 4; j++) {
        dst[r + j] = F4(F4(F4(F4(a[r] * b[j]) + F4(a[r + 1] * b[4 + j])) + F4(a[r + 2] * b[8 + j])) + F4(a[r + 3] * b[12 +
        j]));
      }
    }
    return dst;
  }
  function m4ident(m) {
    m[0] = 1;
    m[1] = 0;
    m[2] = 0;
    m[3] = 0;
    m[4] = 0;
    m[5] = 1;
    m[6] = 0;
    m[7] = 0;
    m[8] = 0;
    m[9] = 0;
    m[10] = 1;
    m[11] = 0;
    m[12] = 0;
    m[13] = 0;
    m[14] = 0;
    m[15] = 1;
    return m;
  }
  function m4() {
    return m4ident(new Float32Array(16));
  }
  function f32dot3(ax, ay, az, bx, by, bz) {
    return F4(F4(F4(ax * bx) + F4(ay * by)) + F4(az * bz));
  }
  function norm3(out, x, y, z) {
    var len = F4(sqrt3(f32dot3(x, y, z, x, y, z)));
    if (len > 0) {
      out[0] = F4(x / len);
      out[1] = F4(y / len);
      out[2] = F4(z / len);
    } else {
      out[0] = x;
      out[1] = y;
      out[2] = z;
    }
    return out;
  }
  var __extends4, F4, trunc2, sin5, cos5, sqrt3, sincos2, SC5, TWO_PI_F, PI_F3, TAU_F32, F300, F0_015, F1_096, F0_62, F9000,
  F2552, FOV_F, F2PI300, F1_300, K32767, F1_9000, F0_32, T4, T2, ORD9, ORD8, ORD11, oi, ORD8AB, ORD8ABC, ORD8ABCD, AB8, ABC8,
  CS, D2, prim2, BatteryDraw2, CDotPlane, CJDar;
  var init_draws_a = __esm({
    "upstream/visualizers/src/battery/draws-a.ts": function() {
      init_ns();
      init_rand();
      init_draws();
      init_x872();
      init_msvcrt();
      __extends4 = /* @__PURE__ */ (function() {
        var extendStatics = function(d, b) {
          extendStatics = Object.setPrototypeOf || { __proto__: [] } instanceof Array && function(d2, b2) {
            d2.__proto__ = b2;
          } || function(d2, b2) {
            for (var p in b2) if (Object.prototype.hasOwnProperty.call(b2, p)) d2[p] = b2[p];
          };
          return extendStatics(d, b);
        };
        return function(d, b) {
          if (typeof b !== "function" && b !== null)
            throw new TypeError("Class extends value " + String(b) + " is not a constructor or null");
          extendStatics(d, b);
          function __() {
            this.constructor = d;
          }
          d.prototype = b === null ? Object.create(b) : (__.prototype = b.prototype, new __());
        };
      })();
      F4 = Math.fround;
      trunc2 = Math.trunc;
      sin5 = A.sin || Math.sin;
      cos5 = A.cos || Math.cos;
      sqrt3 = Math.sqrt;
      sincos2 = A.sincos;
      SC5 = new Float64Array(2);
      TWO_PI_F = 6.2831854820251465;
      PI_F3 = 3.1415927410125732;
      TAU_F32 = F4(6.2831855);
      F300 = F4(300);
      F0_015 = F4(0.015);
      F1_096 = F4(1.096);
      F0_62 = F4(0.6);
      F9000 = F4(9e3);
      F2552 = F4(255);
      FOV_F = F4(1.0471975803375244);
      F2PI300 = 0.02094395086169243;
      F1_300 = 0.0033333334140479565;
      K32767 = 30518509447574615e-21;
      F1_9000 = 11111111234640703e-20;
      F0_32 = F4(0.3);
      T4 = new Float64Array(4);
      T2 = new Float64Array(2);
      ORD9 = [
        2,
        1,
        0,
        3,
        3,
        1,
        2,
        0,
        0,
        3,
        1,
        2,
        2,
        0,
        3,
        1,
        2,
        3,
        0,
        1,
        0,
        1,
        3,
        2,
        0,
        3,
        2,
        1,
        3,
        2,
        1,
        0,
        2,
        3,
        0,
        1,
        1,
        0,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        0,
        2,
        3,
        0,
        1,
        1,
        0,
        3,
        2,
        2,
        3,
        0,
        1,
        3,
        2,
        1,
        0
      ];
      ORD8 = [
        2,
        1,
        0,
        3,
        3,
        1,
        2,
        0,
        0,
        3,
        1,
        2,
        2,
        0,
        3,
        1,
        2,
        3,
        1,
        0,
        1,
        0,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        0,
        2,
        3,
        1,
        0,
        1,
        0,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        0,
        2,
        3,
        1,
        0,
        1,
        0,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        0
      ];
      ORD11 = [];
      for (oi = 0; oi < 16; oi++)
        ORD11.push(0, 1, 2, 3);
      ORD8AB = [
        2,
        1,
        0,
        3,
        3,
        1,
        2,
        0,
        2,
        0,
        3,
        1,
        1,
        3,
        0,
        2,
        2,
        0,
        3,
        1,
        3,
        2,
        1,
        0,
        1,
        3,
        2,
        0,
        3,
        2,
        1,
        0,
        2,
        0,
        3,
        1,
        3,
        2,
        1,
        0,
        1,
        3,
        2,
        0,
        3,
        2,
        1,
        0,
        2,
        0,
        3,
        1,
        3,
        2,
        1,
        0,
        1,
        3,
        2,
        0,
        3,
        2,
        1,
        0
      ];
      ORD8ABC = [
        3,
        2,
        0,
        1,
        0,
        1,
        3,
        2,
        0,
        1,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        0,
        1,
        0,
        1,
        3,
        2,
        0,
        1,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        0,
        1,
        0,
        1,
        3,
        2,
        0,
        1,
        3,
        2,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        0,
        3,
        2,
        0,
        1,
        1,
        3,
        2,
        0,
        0,
        3,
        2,
        1
      ];
      ORD8ABCD = [
        0,
        1,
        3,
        2,
        1,
        3,
        2,
        0,
        0,
        3,
        2,
        1,
        1,
        0,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        3,
        2,
        0,
        0,
        3,
        2,
        1,
        1,
        0,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        3,
        2,
        0,
        0,
        3,
        2,
        1,
        1,
        0,
        3,
        2,
        0,
        1,
        3,
        2,
        1,
        3,
        2,
        0,
        0,
        3,
        2,
        1,
        1,
        0,
        3,
        2
      ];
      AB8 = new Float64Array(16);
      ABC8 = new Float64Array(16);
      CS = new Float64Array(2);
      D2 = A.BatteryDraws = A.BatteryDraws || {};
      prim2 = D2.prim = D2.prim || {};
      BatteryDraw2 = prim2.BatteryDraw;
      CDotPlane = (function(_super) {
        __extends4(CDotPlane2, _super);
        function CDotPlane2() {
          var _this = _super.call(this, 2) || this;
          _this.build = 12;
          _this.gridCapacity = 50;
          _this.cachedW = 0;
          _this.cachedH = 0;
          _this.grid = new Float32Array(2500 * 5);
          _this.eye = new Float32Array([64, 57, 51.5298]);
          _this.target = new Float32Array(3);
          _this.up = new Float32Array([0, 1, 0]);
          _this.zn = F4(-1);
          _this.fov = FOV_F;
          _this.V = m4();
          _this.P = m4();
          _this.VP = m4();
          _this.viewDir = new Float32Array(3);
          _this.ringRow = 0;
          _this.spinX = 0;
          _this.spinY = 0;
          _this.spinZ = 0;
          _this.angleX = 0;
          _this.angleY = 0;
          _this.angleZ = 0;
          _this.A = m4();
          _this.B = m4();
          _this.C = m4();
          _this.D = m4();
          _this.M = m4();
          _this.t1 = m4();
          _this.t2 = m4();
          _this.t3 = m4();
          _this.translateDirty = false;
          _this.camZ = F4(1);
          _this.matrixDirty = false;
          _this.gravity = F4(0.01);
          _this.vel0 = 0;
          _this.resetTransforms();
          return _this;
        }
        CDotPlane2.prototype.resetTransforms = function() {
          m4ident(this.A);
          m4ident(this.B);
          m4ident(this.C);
          m4ident(this.D);
          this.spinX = this.spinY = this.spinZ = 0;
          this.angleX = this.angleY = this.angleZ = 0;
          this.gravity = F4(0.01);
          this.vel0 = 0;
          this.matrixDirty = true;
        };
        CDotPlane2.prototype.randomize = function() {
          this.resetTransforms();
          this.cachedW = 0;
          this.cachedH = 0;
          this.dbl0 = A.rand() % 28 + 20;
          var r1 = A.rand(), r2 = A.rand(), r3 = A.rand();
          if (this.build !== 12) {
            this.dbl1 = (r1 % 4 === 0 ? 4 : 0) | (r2 % 4 === 0 ? 2 : 0) | (r3 % 4 === 0 ? 1 : 0);
            return this;
          }
          this.dbl1 = ((r1 % 4 === 0 ? 1 : 0) | (r2 % 4 === 0 ? 2 : 0) | (r3 % 4 === 0 ? 4 : 0)) & 255;
          return this;
        };
        CDotPlane2.prototype.onKey = function(ch) {
          var f2;
          if (ch === 68)
            f2 = F4(F4(F4(100) - this.camZ) - F4(1));
          else if (ch === 100)
            f2 = F4(F4(F4(100) - this.camZ) + F4(1));
          else
            return;
          this.matrixDirty = true;
          this.translateDirty = true;
          this.camZ = F4(-F4(f2 - F4(100)));
          this.dbl3 = this.camZ;
        };
        CDotPlane2.prototype.buildCamera = function(W5, H) {
          if (this.build !== 12) {
            this.buildCameraX(W5, H);
            return;
          }
          var ex = this.eye[0], ey = this.eye[1], ez = this.eye[2];
          var d = norm3(this.viewDir, F4(ex - this.target[0]), F4(ey - this.target[1]), F4(ez - this.target[2]));
          var dx = d[0], dy = d[1], dz = d[2];
          var ux = this.up[0], uy = this.up[1], uz = this.up[2];
          var t = F4(F4(F4(uy * dy) + F4(ux * dx)) + F4(uz * dz));
          var u2 = norm3(new Float32Array(3), F4(ux - F4(dx * t)), F4(uy - F4(dy * t)), F4(uz - F4(dz * t)));
          var r = norm3(new Float32Array(3), F4(F4(u2[2] * dy) - F4(u2[1] * dz)), F4(F4(u2[0] * dz) - F4(u2[2] * dx)), F4(
          F4(u2[1] * dx) - F4(u2[0] * dy)));
          var V = this.V;
          V[0] = r[0];
          V[1] = u2[0];
          V[2] = dx;
          V[3] = 0;
          V[4] = r[1];
          V[5] = u2[1];
          V[6] = dy;
          V[7] = 0;
          V[8] = r[2];
          V[9] = u2[2];
          V[10] = dz;
          V[11] = 0;
          V[12] = F4(-f32dot3(ex, ey, ez, r[0], r[1], r[2]));
          V[13] = F4(-f32dot3(ex, ey, ez, u2[0], u2[1], u2[2]));
          V[14] = F4(-f32dot3(ex, ey, ez, dx, dy, dz));
          V[15] = 1;
          var m = W5 < H ? W5 : H, zn = this.zn;
          var tanHalf = F4(Math.tan(F4(this.fov * F4(0.5))));
          var zf = F4(zn + F4(0.01));
          var bottom = F4(tanHalf * zn), top = F4(-bottom);
          var w0 = F4(F4(0) - F4(m));
          var sx = top !== bottom ? F4(w0 / F4(top - bottom)) : 1;
          var sy = bottom !== top ? F4(w0 / F4(bottom - top)) : 1;
          var den = F4(F4(zn * zn) * F4(F4(1e3) - zf));
          var sz = den !== 0 ? F4(F4(F4(zn - zf) * F4(zn - F4(1e3))) / den) : 1;
          var tx = top !== bottom ? F4(F4(F4(F4(m) * top) - F4(bottom * 0)) / F4(top - bottom)) : 1;
          var den2 = F4(F4(zf - F4(1e3)) * zn);
          var tz = den2 !== 0 ? F4(F4(F4(zn - F4(1e3)) * zf) / den2) : 1;
          var q = zn !== 0 ? F4(F4(-1) / zn) : F4(-1);
          var P1 = this.t1, Q3 = this.t2;
          m4ident(P1);
          P1[0] = sx;
          P1[5] = sy;
          P1[10] = sz;
          P1[12] = tx;
          P1[13] = tx;
          P1[14] = tz;
          m4ident(Q3);
          Q3[11] = q;
          m4mul(Q3, P1, this.P);
          m4mul(V, this.P, this.VP);
        };
        CDotPlane2.prototype.buildCameraX = function(W5, H) {
          var b = this.build, ex = this.eye[0], ey = this.eye[1], ez = this.eye[2];
          var d = norm3X(b, this.viewDir, F4(ex - this.target[0]), F4(ey - this.target[1]), F4(ez - this.target[2]));
          var dx = d[0], dy = d[1], dz = d[2];
          var ux = this.up[0], uy = this.up[1], uz = this.up[2];
          var t = b === 11 ? F4(uy * dy + ux * dx + uz * dz) : dy * uy + dz * uz + dx * ux;
          var u2 = norm3X(b, new Float32Array(3), F4(ux - dx * t), F4(uy - dy * t), F4(uz - dz * t));
          var r = norm3X(b, new Float32Array(3), F4(dy * u2[2] - dz * u2[1]), F4(dz * u2[0] - u2[2] * dx), F4(dx * u2[1] -
          dy * u2[0]));
          var V = this.V;
          V[0] = r[0];
          V[1] = u2[0];
          V[2] = dx;
          V[3] = 0;
          V[4] = r[1];
          V[5] = u2[1];
          V[6] = dy;
          V[7] = 0;
          V[8] = r[2];
          V[9] = u2[2];
          V[10] = dz;
          V[11] = 0;
          if (b === 8) {
            V[12] = F4(-(r[0] * ex + r[2] * ez + r[1] * ey));
            V[13] = F4(-(u2[0] * ex + u2[2] * ez + u2[1] * ey));
            V[14] = F4(-(dx * ex + dy * ey + dz * ez));
          } else if (b === 11) {
            V[12] = -F4(ey * r[1] + ex * r[0] + ez * r[2]);
            V[13] = -F4(ey * u2[1] + ex * u2[0] + ez * u2[2]);
            V[14] = -F4(ey * dy + ex * dx + ez * dz);
          } else {
            V[12] = F4(-(r[2] * ez + r[1] * ey + r[0] * ex));
            V[13] = F4(-(u2[2] * ez + u2[1] * ey + u2[0] * ex));
            V[14] = F4(-(dy * ey + dz * ez + dx * ex));
          }
          V[15] = 1;
          var m = W5 < H ? W5 : H, zn = this.zn, fov = this.fov;
          var P1 = this.t1, Q3 = this.t2, o = b === 8 ? ORD8 : b === 11 ? ORD11 : ORD9;
          m4ident(P1);
          var bb, nb, zf, tx;
          if (b === 8) {
            tan87(fov * 0.5, T2);
            bb = mulExt(zn, T2[0], T2[1]);
            nb = F4(-bb);
            var zf53 = zn + F4(0.01), zfF = F4(zf53), K2 = F4(zn - 1e3), den1 = nb - bb;
            P1[0] = F4(-m / F4(den1));
            P1[5] = F4(-m / (bb - nb));
            P1[10] = F4((zn - zf53) * K2 / ((1e3 - zf53) * zn * zn));
            P1[12] = P1[13] = F4(nb * m / den1);
            P1[14] = F4(K2 * zfF / ((zfF - 1e3) * zn));
          } else {
            if (b === 11) {
              tanExt32(F4(fov * 0.5), T2);
              bb = F4(f32Ext(T2[0], T2[1]) * zn);
              nb = F4(-bb);
            } else {
              tan87(fov * 0.5, T2);
              var b53 = mulExt(zn, T2[0], T2[1]);
              bb = F4(b53);
              nb = F4(-b53);
            }
            zf = F4(zn + F4(0.01));
            P1[0] = nb !== bb ? F4((0 - m) / (nb - bb)) : 1;
            P1[5] = bb !== nb ? F4((0 - m) / (bb - nb)) : 1;
            var den = b === 11 ? zn * zn * (1e3 - zf) : (1e3 - zf) * zn * zn;
            P1[10] = den !== 0 ? F4((zn - zf) * (zn - 1e3) / den) : 1;
            tx = nb !== bb ? (m * nb - 0 * bb) / (nb - bb) : 1;
            P1[12] = P1[13] = F4(tx);
            var den2 = (zf - 1e3) * zn;
            P1[14] = den2 !== 0 ? F4(b === 11 ? zf * (zn - 1e3) / den2 : (zn - 1e3) * zf / den2) : 1;
          }
          m4ident(Q3);
          Q3[11] = b === 8 || zn !== 0 ? F4(-1 / zn) : -1;
          m4mulX(Q3, P1, this.P, o);
          m4mulX(V, this.P, this.VP, o);
        };
        CDotPlane2.prototype.update = function(level) {
          var g = this.grid, N2, i, col, row, k, base, x86 = this.build !== 12;
          if (level.state !== 1) {
            N2 = trunc2(this.dbl0);
            if (N2 > this.gridCapacity)
              N2 = this.gridCapacity;
            var f0 = level.freq[0], f1 = level.freq[1];
            var half = N2 / 2 | 0, z0 = F4(-F4(F4(N2) * F4(0.5))), vel0 = this.vel0;
            i = 1;
            for (col = 0; col < N2; col++) {
              base = (this.ringRow * 50 + col) * 5;
              g[base] = col - half;
              var v = (f0[i] > f1[i] ? f0[i] : f1[i]) >> 2;
              g[base + 1] = x86 ? F4(v * F0_015 * v) : F4(F4(v * F0_015) * v);
              g[base + 2] = z0;
              g[base + 3] = 1;
              g[base + 4] = vel0;
              var next = trunc2(x86 ? i * F1_096 : F4(F4(i) * F1_096));
              i = next > i ? next : i + 1;
            }
            this.ringRow++;
            if (this.ringRow >= N2)
              this.ringRow -= N2;
            row = this.ringRow;
            var grav = this.gravity;
            for (k = 0; k < N2 - 1; k++) {
              if (row >= N2)
                row -= N2;
              base = row * 250;
              for (col = 0; col < N2; col++, base += 5) {
                g[base + 2] = F4(g[base + 2] + 1);
                var y = g[base + 1];
                if (y > 0) {
                  var vel = g[base + 4];
                  y = F4(y - vel);
                  g[base + 1] = y < 0 ? 0 : y;
                  g[base + 4] = F4(vel + grav);
                }
              }
              row++;
            }
          }
          if (x86) {
            this.spinX86();
            return;
          }
          var mask = trunc2(this.dbl1) >>> 0;
          var dirty = this.matrixDirty, n, a, ca, sa, M3;
          if (mask & 1) {
            n = ++this.spinX;
            a = F4(F4(F4(n) * TAU_F32) / F300);
            this.angleX = a;
            ca = F4(cos5(a));
            sa = F4(sin5(a));
            M3 = this.A;
            M3[0] = 1;
            M3[1] = 0;
            M3[2] = 0;
            M3[3] = 0;
            M3[4] = 0;
            M3[5] = ca;
            M3[6] = F4(-sa);
            M3[7] = 0;
            M3[8] = 0;
            M3[9] = sa;
            M3[10] = ca;
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinX = 0;
              this.angleX = 0;
            }
            this.matrixDirty = true;
            dirty = true;
          }
          if (mask & 2) {
            n = ++this.spinY;
            a = F4(F4(F4(n) * TAU_F32) / F300);
            this.angleY = a;
            ca = F4(cos5(a));
            sa = F4(sin5(a));
            M3 = this.B;
            M3[0] = ca;
            M3[1] = 0;
            M3[2] = F4(-sa);
            M3[3] = 0;
            M3[4] = 0;
            M3[5] = 1;
            M3[6] = 0;
            M3[7] = 0;
            M3[8] = sa;
            M3[9] = 0;
            M3[10] = ca;
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinY = 0;
              this.angleY = 0;
            }
            this.matrixDirty = true;
            dirty = true;
          }
          if (mask & 4) {
            n = ++this.spinZ;
            a = F4(F4(F4(n) * TAU_F32) / F300);
            this.angleZ = a;
            ca = F4(cos5(a));
            sa = F4(sin5(a));
            M3 = this.C;
            M3[0] = ca;
            M3[1] = F4(-sa);
            M3[2] = 0;
            M3[3] = 0;
            M3[4] = sa;
            M3[5] = ca;
            M3[6] = 0;
            M3[7] = 0;
            M3[8] = 0;
            M3[9] = 0;
            M3[10] = 1;
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinZ = 0;
              this.angleZ = 0;
            }
            this.matrixDirty = true;
            dirty = true;
          }
          if (this.translateDirty) {
            var z = this.camZ, dir = this.viewDir;
            m4ident(this.D);
            this.D[12] = F4(z * dir[0]);
            this.D[13] = F4(z * dir[1]);
            this.D[14] = F4(z * dir[2]);
            this.translateDirty = false;
            this.matrixDirty = true;
            dirty = true;
          }
          if (dirty) {
            m4mul(m4mul(m4mul(this.A, this.B, this.t1), this.C, this.t2), this.D, this.t3);
            m4mul(this.t3, this.VP, this.M);
            this.matrixDirty = false;
          }
        };
        CDotPlane2.prototype.spinX86 = function() {
          var b = this.build, mask = trunc2(this.dbl1) >>> 0, n, a, a53, M3;
          if (mask & 1) {
            n = ++this.spinX;
            a = F4(b === 11 ? n * TWO_PI_F / 300 : n * F2PI300);
            this.angleX = a;
            spinCS(b, a, CS);
            M3 = this.A;
            M3[0] = 1;
            M3[1] = 0;
            M3[2] = 0;
            M3[3] = 0;
            M3[4] = 0;
            M3[5] = CS[0];
            M3[6] = -CS[1];
            M3[7] = 0;
            M3[8] = 0;
            M3[9] = CS[1];
            M3[10] = CS[0];
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinX = 0;
              this.angleX = 0;
            }
            this.matrixDirty = true;
          }
          if (mask & 2) {
            n = ++this.spinY;
            a53 = b === 11 ? n * TWO_PI_F / 300 : b === 8 ? n * F2PI300 : n * TWO_PI_F * F1_300;
            a = F4(a53);
            this.angleY = a;
            spinCS(b, a, CS);
            M3 = this.B;
            M3[0] = b === 11 ? CS[0] : this.cos53(a53);
            M3[1] = 0;
            M3[2] = -CS[1];
            M3[3] = 0;
            M3[4] = 0;
            M3[5] = 1;
            M3[6] = 0;
            M3[7] = 0;
            M3[8] = CS[1];
            M3[9] = 0;
            M3[10] = CS[0];
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinY = 0;
              this.angleY = 0;
            }
            this.matrixDirty = true;
          }
          if (mask & 4) {
            n = ++this.spinZ;
            a53 = b === 11 ? n * TWO_PI_F / 300 : b === 8 ? n * F2PI300 : n * TWO_PI_F * F1_300;
            a = F4(a53);
            this.angleZ = a;
            spinCS(b, a, CS);
            M3 = this.C;
            M3[0] = b === 11 ? CS[0] : this.cos53(a53);
            M3[1] = -CS[1];
            M3[2] = 0;
            M3[3] = 0;
            M3[4] = CS[1];
            M3[5] = CS[0];
            M3[6] = 0;
            M3[7] = 0;
            M3[8] = 0;
            M3[9] = 0;
            M3[10] = 1;
            M3[11] = 0;
            M3[12] = 0;
            M3[13] = 0;
            M3[14] = 0;
            M3[15] = 1;
            if (n === 300) {
              this.spinZ = 0;
              this.angleZ = 0;
            }
            this.matrixDirty = true;
          }
          if (this.translateDirty) {
            var z = this.camZ, dir = this.viewDir;
            m4ident(this.D);
            this.D[12] = F4(dir[0] * z);
            this.D[13] = F4(dir[1] * z);
            this.D[14] = F4(dir[2] * z);
            this.translateDirty = false;
            this.matrixDirty = true;
          }
          if (this.matrixDirty) {
            if (b === 8) {
              chain8(this.A, this.B, this.C, this.D, this.t3);
              m4mulX(this.t3, this.VP, this.M, ORD8);
            } else {
              var o = b === 11 ? ORD11 : ORD9;
              m4mulX(m4mulX(m4mulX(m4mulX(this.A, this.B, this.t1, o), this.C, this.t2, o), this.D, this.t3, o), this.VP,
              this.M, o);
            }
            this.matrixDirty = false;
          }
        };
        CDotPlane2.prototype.cos53 = function(a) {
          sincos87(a, T4);
          return f32Ext(T4[2], T4[3]);
        };
        CDotPlane2.prototype.draw = function(ctx) {
          var W5 = ctx.w, H = ctx.h, buf = ctx.buf;
          if (W5 !== this.cachedW || H !== this.cachedH) {
            this.cachedW = W5;
            this.cachedH = H;
            this.eye[0] = W5 / 2 | 0;
            this.eye[1] = H / 2 | 0;
            this.eye[2] = H / 2 | 0;
            this.translateDirty = true;
            this.matrixDirty = true;
            this.camZ = F4(F4(W5) * F0_62);
            this.dbl3 = this.camZ;
            this.buildCamera(W5, H);
          }
          this.update(ctx.level);
          var N2 = trunc2(this.dbl0);
          if (N2 > this.gridCapacity)
            N2 = this.gridCapacity;
          var g = this.grid, M3 = this.M;
          var m00 = M3[0], m01 = M3[1], m03 = M3[3], m10 = M3[4], m11 = M3[5], m13 = M3[7], m20 = M3[8], m21 = M3[9], m23 = M3[11],
          m30 = M3[12], m31 = M3[13], m33 = M3[15];
          var xoff = W5 > H ? W5 - H >> 1 : 0;
          if (this.build !== 12) {
            this.projectX(buf, W5, H, N2, xoff);
            return;
          }
          for (var row = 0; row < N2; row++) {
            var base = row * 250;
            for (var col = 0; col < N2; col++, base += 5) {
              var px = g[base], py = g[base + 1], pz = g[base + 2], pw = g[base + 3];
              var ow = F4(F4(F4(F4(px * m03) + F4(py * m13)) + F4(pz * m23)) + F4(pw * m33));
              if (ow < 0) {
                var ox = F4(F4(F4(F4(px * m00) + F4(py * m10)) + F4(pz * m20)) + F4(pw * m30));
                var oy = F4(F4(F4(F4(px * m01) + F4(py * m11)) + F4(pz * m21)) + F4(pw * m31));
                var x = trunc2(F4(ox / ow)) + xoff, y = trunc2(F4(oy / ow));
                if (x >= 0 && x < W5 && y >= 0 && y < H)
                  buf[y * W5 + x] = 254;
              }
            }
          }
        };
        CDotPlane2.prototype.projectX = function(buf, W5, H, N2, xoff) {
          var g = this.grid, M3 = this.M, b = this.build;
          var m00 = M3[0], m01 = M3[1], m03 = M3[3], m10 = M3[4], m11 = M3[5], m13 = M3[7], m20 = M3[8], m21 = M3[9], m23 = M3[11],
          m30 = M3[12], m31 = M3[13], m33 = M3[15];
          for (var row = 0; row < N2; row++) {
            var base = row * 250;
            for (var col = 0; col < N2; col++, base += 5) {
              var px = g[base], py = g[base + 1], pz = g[base + 2], pw = g[base + 3], ow, ox, oy, x, y;
              if (b === 11) {
                ow = F4(px * m03 + py * m13 + pz * m23 + pw * m33);
                if (!(ow < 0))
                  continue;
                ox = F4(px * m00 + py * m10 + pz * m20 + pw * m30);
                oy = F4(px * m01 + py * m11 + pz * m21 + pw * m31);
              } else {
                ow = F4(pw * m33 + px * m03 + pz * m23 + py * m13);
                if (!(ow < 0))
                  continue;
                ox = F4(pw * m30 + pz * m20 + py * m10 + px * m00);
                oy = F4(pw * m31 + px * m01 + pz * m21 + py * m11);
              }
              if (b === 8 || b === 11) {
                x = trunc2(ox / ow) + xoff;
                y = trunc2(oy / ow);
              } else {
                var inv = 1 / ow;
                x = trunc2(ox * inv) + xoff;
                y = trunc2(inv * oy);
              }
              if (x >= 0 && x < W5 && y >= 0 && y < H)
                buf[y * W5 + x] = 254;
            }
          }
        };
        return CDotPlane2;
      })(BatteryDraw2);
      CJDar = (function(_super) {
        __extends4(CJDar2, _super);
        function CJDar2() {
          var _this = _super.call(this, 2) || this;
          _this.build = 12;
          _this.dbl1 = 1;
          _this.nSeg = 0;
          _this.ax = 0;
          _this.ay = 0;
          _this.fx = 0;
          _this.fy = 0;
          _this.vx = 0;
          _this.vy = 0;
          _this.minX = 0;
          _this.minY = 0;
          _this.maxX = 512;
          _this.maxY = 352;
          _this.sizeX = 40;
          _this.sizeY = 40;
          _this.colour = A.rand() % 256;
          var r = A.rand();
          _this.toggle = 0;
          _this.phase = F4(F4(F4(r) / F4(32767)) * F4(PI_F3));
          var ry = A.rand(), rx = A.rand();
          _this.ay = ry % 200;
          _this.fy = F4(_this.ay);
          _this.ax = rx % 200;
          _this.fx = F4(_this.ax);
          var rvy = A.rand(), rvx = A.rand();
          _this.vy = F4(F4(rvy) / F4(32767));
          _this.vx = F4(F4(rvx) / F4(32767));
          _this.dbl6 = 100;
          _this.rPhase = r;
          _this.rV1 = rvy;
          _this.rV2 = rvx;
          _this.fresh = true;
          return _this;
        }
        CJDar2.prototype.setBuild = function(b) {
          if (!this.fresh)
            return;
          var r = this.rPhase;
          this.phase = b === 12 ? F4(F4(F4(r) / F4(32767)) * F4(PI_F3)) : b === 11 ? r / 32767 * PI_F3 : r * K32767 * PI_F3;
          this.setVel(this.rV1, this.rV2, b);
        };
        CJDar2.prototype.setVel = function(r1, r2, b) {
          if (b === 12) {
            this.vy = F4(F4(r1) / F4(32767));
            this.vx = F4(F4(r2) / F4(32767));
          } else if (b === 11) {
            this.vx = F4(r1 / 32767);
            this.vy = F4(r2 / 32767);
          } else {
            this.vy = F4(r1 * K32767);
            this.vx = F4(r2 * K32767);
          }
        };
        CJDar2.prototype.randomize = function() {
          this.fresh = false;
          if (this.build !== 12)
            return this.randomizeX();
          this.dbl0 = A.rand() % 100 + 5;
          this.dbl1 = A.rand() % 4;
          this.dbl2 = A.rand() % 2;
          this.dbl3 = F4(Math.pow(2, A.rand() % 4 + 2));
          this.dbl4 = F4(F4(F4(F4(A.rand()) / F4(32767)) * F4(1.5)) + F4(0.3));
          this.dbl5 = A.rand() % 2;
          this.dbl6 = A.rand() % 95 + 5;
          this.colour = A.rand() & 255;
          var ry = A.rand(), rx = A.rand();
          this.ay = ry % 200;
          this.fy = F4(this.ay);
          this.ax = rx % 200;
          this.fx = F4(this.ax);
          var rvy = A.rand(), rvx = A.rand();
          this.vy = F4(F4(rvy) / F4(32767));
          this.vx = F4(F4(rvx) / F4(32767));
          return this;
        };
        CJDar2.prototype.randomizeX = function() {
          var b = this.build;
          this.dbl0 = A.rand() % 100 + 5;
          this.dbl1 = A.rand() % 4;
          this.dbl2 = A.rand() % 2;
          this.dbl3 = Math.pow(2, A.rand() % 4 + 2);
          var r = A.rand();
          this.dbl4 = (b === 11 ? r / 32767 * 1.5 : r * K32767 * 1.5) + F0_32;
          this.dbl5 = A.rand() % 2;
          this.dbl6 = A.rand() % 95 + 5;
          this.colour = A.rand() & 255;
          var ry = A.rand(), rx = A.rand();
          this.ay = ry % 200;
          this.fy = F4(this.ay);
          this.ax = rx % 200;
          this.fx = F4(this.ax);
          var r1 = A.rand(), r2 = A.rand();
          this.setVel(r1, r2, b);
          return this;
        };
        CJDar2.prototype.bounce = function(dt) {
          if (this.build !== 12) {
            this.bounceX(dt);
            return;
          }
          this.fx = F4(F4(this.vx * dt) + this.fx);
          this.fy = F4(F4(this.vy * dt) + this.fy);
          var x = trunc2(this.fx), y = trunc2(this.fy);
          this.ax = x;
          this.ay = y;
          if (x + this.sizeX >= this.maxX && this.vx > 0 || x <= this.minX && this.vx < 0)
            this.vx = F4(-this.vx);
          if (y <= this.minY && this.vy < 0 || y + this.sizeY >= this.maxY && this.vy > 0)
            this.vy = F4(-this.vy);
        };
        CJDar2.prototype.bounceX = function(dt) {
          var fx53 = dt * this.vx + this.fx;
          this.fx = F4(fx53);
          this.fy = F4(dt * this.vy + this.fy);
          var x = trunc2(this.build === 11 ? this.fx : fx53), y = trunc2(this.fy);
          this.ax = x;
          this.ay = y;
          if (x + this.sizeX >= this.maxX && this.vx > 0 || x <= this.minX && this.vx < 0)
            this.vx = F4(-this.vx);
          if (y <= this.minY && this.vy < 0 || y + this.sizeY >= this.maxY && this.vy > 0)
            this.vy = F4(-this.vy);
        };
        CJDar2.prototype.draw = function(ctx) {
          if (this.dbl3 === 0)
            return;
          var nSeg = this.nSeg = trunc2(this.dbl3);
          var W5 = ctx.w, H = ctx.h, buf = ctx.buf, b = this.build;
          this.fresh = false;
          var f0 = ctx.level.freq[0], f1 = ctx.level.freq[1];
          this.bounce(F4(6));
          var sum = f1[0] + f0[1] + f0[0];
          var inc = b === 12 ? F4(F4(sum) / F9000) : b === 11 ? sum / 9e3 : sum * F1_9000;
          this.colour = (this.colour - trunc2(inc * -6)) % 256 & 255;
          this.phase += inc;
          if (this.phase > TWO_PI_F)
            this.phase -= TWO_PI_F;
          var cx = W5 >> 1, cy = H >> 1;
          var R4 = A.rand() % (W5 >> 1);
          var total = 0;
          for (var k = 0; k < 512; k++)
            total += f1[2 * k + 1] + f0[2 * k];
          var step = 1024 / nSeg | 0;
          if (total === 0 || step === 0 || nSeg <= 0)
            return;
          var mode = trunc2(this.dbl1), gain = this.dbl4, mirror = this.dbl2 === 0, useLines = this.dbl5 === 0, stroke = prim2.
          Stroke;
          var norm2 = F4(F4(step) * F2552), invNorm = 1 / (step * 255);
          var acc = 0, x0 = cx, y0 = cy, off = 0, s, segSum, ia, negate, ang, rad, x1, y1;
          for (s = 0; s < nSeg; s++) {
            segSum = 0;
            if (step > 1) {
              for (k = 0; k <= (step - 2) / 2; k++) {
                ia = 1024 - off - 2 * k;
                segSum += (ia === 1024 ? f1[0] : f0[ia]) + f1[1023 - off - 2 * k];
              }
            }
            acc += trunc2(segSum);
            rad = acc * R4 / total;
            var delta = (b === 9 || b === 10 ? segSum * invNorm : segSum / norm2) * gain;
            if (mode === 0)
              negate = (s & 1) === 0;
            else if (mode === 1) {
              this.toggle = (this.toggle + 1) % 2;
              negate = this.toggle === 0;
            } else
              negate = A.rand() % 2 === 1;
            ang = this.phase + (negate ? -delta : delta);
            if (b === 12) {
              sincos2(ang, SC5);
              x1 = trunc2(SC5[1] * rad) + cx;
              y1 = trunc2(SC5[0] * rad) + cy;
            } else if (b === 11) {
              cosExt32(ang, T2);
              x1 = trunc2(mulExt(rad, T2[0], T2[1])) + cx;
              sinExt32(ang, T2);
              y1 = trunc2(mulExt(rad, T2[0], T2[1])) + cy;
            } else {
              sincos87(ang, T4);
              x1 = trunc2(mulExt(rad, T4[2], T4[3])) + cx;
              y1 = trunc2(mulExt(rad, T4[0], T4[1])) + cy;
            }
            stroke(buf, W5, H, x0, y0, x1, y1, this.ax, this.ay, 100, this.colour, 255, useLines, 3, b);
            if (mirror)
              stroke(buf, W5, H, W5 - x0, H - y0, W5 - x1, H - y1, W5 - this.ax, H - this.ay, 100, this.colour, 255, useLines,
              3, b);
            x0 = x1;
            y0 = y1;
            off += step;
          }
        };
        return CJDar2;
      })(BatteryDraw2);
      D2.CDotPlane = CDotPlane;
      D2.CJDar = CJDar;
    }
  });

  // upstream/visualizers/src/battery/kernel-wasm.ts
  var BATTERY_WASM;
  var init_kernel_wasm = __esm({
    "upstream/visualizers/src/battery/kernel-wasm.ts": function() {
      BATTERY_WASM = "AGFzbQEAAAABDAJgBH9/f38AYAABfwMEAwABAAUDAQAAByYECGhlYXBCYXNlAAEEYmx1cgACB3BhbGV0dGUAAAZtZW1vcnkCAA\
qkBAM0AQF/A0AgAyAESgRAIAIgBEECdGogASAAIARqLQAAQQJ0aigCADYCACAEQQFqIQQMAQsLCwUAQYAIC+YDAgJ/BXsgA0EBayACbCEFIAIhBANAIAJBEG\
oiAyAFTARAIAEgAmogACACaiICIARr/QAEACIG/YkBIAIgBGr9AAQAIgf9iQH9jgEgAkEBa/0ABAAiCP2JASAC/QAEASIJ/YkB/Y4B/Y4BIAL9AAQAIgr9iQ\
H9jgH9DAIAAgACAAIAAgACAAIAAgD9kQH9DJoZmhmaGZoZmhmaGZoZmhn9ggH9DAEAAQABAAEAAQABAAEAAQD9kQH9DAEAAQABAAEAAQABAAEAAQD9mAH9DP\
4A/gD+AP4A/gD+AP4A/gD9lgEgBv2KASAH/YoB/Y4BIAj9igEgCf2KAf2OAf2OASAK/YoB/Y4B/QwCAAIAAgACAAIAAgACAAIA/ZEB/QyaGZoZmhmaGZoZmh\
maGZoZ/YIB/QwBAAEAAQABAAEAAQABAAEA/ZEB/QwBAAEAAQABAAEAAQABAAEA/ZgB/Qz+AP4A/gD+AP4A/gD+AP4A/ZYB/Wb9CwQAIAMhAgwBCwsDQCACIA\
VIBEAgASACakEBQf4BIAAgAmoiAyAEai0AACADLQABIAMtAAAgAyAEay0AACADQQFrLQAAampqakGaM2xBzBlqQQ92QQFrIgMgA0H+AUobIANBAEwbOgAAIA\
JBAWohAgwBCwsL";
    }
  });

  // upstream/visualizers/src/battery/kernel.ts
  function newArena2(n) {
    if (A.batteryKernel === "js" || broken2)
      return null;
    try {
      if (!M2) {
        var bin = atob(BATTERY_WASM), bytes_1 = new Uint8Array(bin.length);
        for (var i = 0; i < bin.length; i++)
          bytes_1[i] = bin.charCodeAt(i);
        M2 = new WebAssembly.Module(bytes_1);
      }
      var k = new WebAssembly.Instance(M2, {}).exports;
      var s8 = n + 15 & ~15, at = k.heapBase(), bytes = at + 2 * s8 + 4 * s8 + 1024;
      var have = k.memory.buffer.byteLength;
      if (have < bytes)
        k.memory.grow(Math.ceil((bytes - have) / 65536));
      var buf = k.memory.buffer;
      var ar = {
        k: k,
        front: new Uint8Array(buf, at, n),
        back: new Uint8Array(buf, at + s8, n),
        px: new Uint32Array(buf, at + 2 * s8, n),
        pal: new Uint32Array(buf, at + 6 * s8, 256)
      };
      RESIDENT2.set(buf, ar);
      return ar;
    } catch (_a) {
      broken2 = true;
      return null;
    }
  }
  function arenaOf2(a) {
    var mode = A.batteryKernel;
    if (mode === "js")
      return null;
    var ar = RESIDENT2.get(a.buffer) || null;
    if (!ar && mode === "wasm")
      throw new Error("Battery: the WebAssembly kernel is unavailable here");
    return ar;
  }
  function blurWasm(src, dst, w, h) {
    var ar = arenaOf2(src);
    if (!ar || dst.buffer !== src.buffer)
      return false;
    ar.k.blur(src.byteOffset, dst.byteOffset, w, h);
    return true;
  }
  function paletteWasm(src, pal, px, n) {
    var ar = arenaOf2(src);
    if (!ar || px.buffer !== src.buffer)
      return false;
    ar.pal.set(pal);
    ar.k.palette(src.byteOffset, ar.pal.byteOffset, px.byteOffset, n);
    return true;
  }
  var M2, broken2, RESIDENT2;
  var init_kernel = __esm({
    "upstream/visualizers/src/battery/kernel.ts": function() {
      init_ns();
      init_kernel_wasm();
      A.batteryKernel = "auto";
      M2 = null;
      broken2 = false;
      RESIDENT2 = /* @__PURE__ */ new WeakMap();
    }
  });

  // upstream/visualizers/src/battery/index.ts
  var battery_exports = {};
  __export(battery_exports, {
    Battery: function() {
      return Battery;
    }
  });
  function lerp87(a, b, t) {
    return a + Math.trunc((b - a) * t);
  }
  function keyPalette(spec) {
    var k = spec.split(" ").map(function(h) {
      return parseInt(h, 16);
    }), n = k.length, w = 256 / (n - 1) | 0;
    var b = new Uint8Array(1024), start = 0, end = 0, i, c, t;
    for (var j = 0; j < n - 1; j++, start = end) {
      end = j === n - 2 ? 255 : start + w;
      for (i = start; i <= end; i++) {
        t = F322((i - start) / (end - start + 1));
        for (c = 0; c < 3; c++)
          b[i * 4 + c] = lerp87(k[j] >> 16 - 8 * c & 255, k[j + 1] >> 16 - 8 * c & 255, t);
      }
    }
    return b;
  }
  function presetPalette(p) {
    var f2 = p.split(/ [>/] /), a = keyPalette(f2[0]);
    for (var j = 1; j < f2.length; j += 2) {
      var at = f2[j + 1].split("/"), b = keyPalette(f2[j]), t = F322(+at[0] / +at[1]);
      for (var i = 0; i < 1024; i++)
        a[i] = lerp87(a[i], b[i], t);
    }
    return a;
  }
  function line3(buf, w, h, x0, y0, x1, y1, c) {
    var pitch = w, p = pitch * y0 + x0, n = w * h;
    var dy = y1 - y0, sy = dy >= 0 ? pitch : -pitch, ay = dy >= 0 ? dy : -dy;
    var dx = x1 - x0, ax = dx >= 0 ? dx : -dx, sx = dx >= 0 ? 1 : -1, err = 0, i;
    if (ay < ax) {
      for (i = 0; i <= ax; i++) {
        if (p >= 0 && p < n)
          buf[p] = c;
        err += ay;
        p += sx;
        if (err > ax) {
          err -= ax;
          p += sy;
        }
      }
    } else {
      for (i = 0; i <= ay; i++) {
        if (p >= 0 && p < n)
          buf[p] = c;
        err += ax;
        p += sy;
        if (err > ay) {
          err -= ay;
          p += sx;
        }
      }
    }
  }
  function blur(src, dst, w, h) {
    var lut = BLUR_LUT, p, x, base = (h - 1) * w, end = base;
    if (blurWasm(src, dst, w, h)) {
    } else if (LE && (w & 3) === 0 && end > w && src.byteOffset % 4 === 0 && dst.byteOffset % 4 === 0)
      blurRows4(src, dst, w, end);
    else
      for (p = w; p < end; p++)
        dst[p] = lut[src[p - w] + src[p - 1] + src[p] + src[p + 1] + src[p + w]];
    dst[0] = lut[src[1] + src[w] + src[base] + src[w - 1] + src[0]];
    for (x = 1; x < w; x++)
      dst[x] = lut[src[x] + src[x + w] + src[x - 1] + src[x + 1] + src[x + base]];
    for (x = 0; x < w - 1; x++)
      dst[base + x] = lut[src[base - w + x] + src[base + x] + src[x] + src[base + x + 1] + src[base + x - 1]];
    p = h * w - 1;
    dst[p] = lut[src[p] + src[p - 1] + src[base] + src[w - 1] + src[p - w]];
  }
  function blurRows4(src, dst, w, end) {
    var lut = BLUR_LUT;
    var s = new Uint32Array(src.buffer, src.byteOffset, src.length >> 2);
    var d = new Uint32Array(dst.buffer, dst.byteOffset, dst.length >> 2);
    var w4 = w >> 2, e4 = end >> 2, prev = s[w4 - 1], cur = s[w4];
    for (var j = w4; j < e4; j++) {
      var next = s[j + 1], up = s[j - w4], dn = s[j + w4];
      var L = cur << 8 | prev >>> 24, R4 = cur >>> 8 | next << 24;
      var se = (up & M_EVEN) + (L & M_EVEN) + (cur & M_EVEN) + (R4 & M_EVEN) + (dn & M_EVEN);
      var so = (up >>> 8 & M_EVEN) + (L >>> 8 & M_EVEN) + (cur >>> 8 & M_EVEN) + (R4 >>> 8 & M_EVEN) + (dn >>> 8 & M_EVEN);
      d[j] = lut[se & 65535] | lut[so & 65535] << 8 | lut[se >>> 16] << 16 | lut[so >>> 16] << 24;
      prev = cur;
      cur = next;
    }
  }
  function recalc(s) {
    s.buildRow = 0;
    s.mapComplete = false;
  }
  function freeAnimMaps(s) {
    s.animMap = null;
    s.animIdx = 18;
  }
  function allocMaps(s, w, h, animate) {
    if (s.mw === w && s.mh === h && s.map)
      return;
    if (s.map) {
      s.map = null;
      freeAnimMaps(s);
      s.prev = null;
    }
    s.mw = s.mh = s.cx = s.cy = 0;
    if (!(w > 0 || h > 0))
      return;
    s.map = new Int32Array(w * h);
    if (!animate)
      s.animIdx = 18;
    else {
      s.animIdx = 0;
      s.animMap = [];
      for (var k = 0; k < 18; k++)
        s.animMap.push(new Int32Array(w * h));
    }
    s.mw = w;
    s.mh = h;
    s.cx = w >> 1;
    s.cy = h >> 1;
    if (s.setSize)
      s.setSize(w, h);
    recalc(s);
  }
  function storeMapPixel(s, x, y, sx, sy) {
    var off = s.mw * y + x;
    var map = s.map;
    map[off] = s.mw * sy + sx;
    if (!s.building && s.prev && s.prev.map && s.animIdx < 18 && s.animMap) {
      var prev = s.prev.map[off];
      var py = prev / s.mw | 0, px = prev % s.mw;
      for (var k = 1; k <= 18; k++) {
        s.animMap[k - 1][off] = Math.trunc(k * INV19 * (sx - px)) + px + (Math.trunc(k * INV19 * (sy - py)) + py) * s.mw;
      }
    }
  }
  function buildRows(s) {
    if (s.mapComplete || !s.map)
      return;
    if (s.prev && (!s.prev.map || s.mw !== s.prev.mw || s.mh !== s.prev.mh)) {
      s.prev = null;
      freeAnimMaps(s);
    }
    var wrap = s.identityRecovery !== false;
    for (var pass = 0; pass < 3; pass++) {
      var y = s.buildRow;
      for (var x = 0; x < s.mw; x++) {
        WP.x = x;
        WP.y = y;
        s.warp(WP);
        var sx = WP.x | 0, sy = WP.y | 0;
        if (sx < 0 || sx >= s.mw) {
          sx = x;
          if (!wrap)
            sx = 0;
        }
        if (sy < 0 || sy >= s.mh) {
          if (!wrap)
            sy = 0;
          else
            sy = y;
        }
        storeMapPixel(s, x, y, sx, sy);
      }
      s.buildRow = ++y;
      if (y >= s.mh) {
        s.mapComplete = true;
        return;
      }
    }
  }
  function ensureMap(s, w, h) {
    if (w !== s.mw || h !== s.mh)
      allocMaps(s, w, h, false);
    if (s.map && !s.mapComplete) {
      s.animIdx = 18;
      freeAnimMaps(s);
      s.building = true;
      while (!s.mapComplete)
        buildRows(s);
      s.building = false;
    }
    if (s.prev)
      allocMaps(s.prev, 0, 0, 0);
  }
  function selectMap(s) {
    var idx = s.animIdx;
    if (idx >= 18 || !s.animMap)
      return s.map;
    var hold = s.animHold;
    s.animHold = hold - 1;
    if (hold < 1) {
      idx = ++s.animIdx;
      s.animHold = A.rand() % 15 + 1;
      if (idx > 17) {
        freeAnimMaps(s);
        return s.map;
      }
    }
    return s.animMap[idx];
  }
  function makeShift(name) {
    var NS = A.BatteryWarps, Ctor = NS && NS[name];
    if (!Ctor && NS && NS.list) {
      var L = NS.list();
      Ctor = L && L[SHIFT_NAMES.indexOf(name)];
    }
    var s = Ctor ? new Ctor() : {
      warp: function() {
      },
      randomize: function() {
      },
      setParams: function() {
      },
      setSize: function() {
      },
      placeholder: true
    };
    s.className = name;
    if (s.compatMask === void 0)
      s.compatMask = SHIFT_MASK[name] || 0;
    if (s.identityRecovery === void 0)
      s.identityRecovery = !NO_IDENTITY[name];
    s.map = null;
    s.animMap = null;
    s.animIdx = 18;
    s.animHold = 15;
    s.mapComplete = false;
    s.building = false;
    s.buildRow = 0;
    s.mw = 0;
    s.mh = 0;
    s.cx = 0;
    s.cy = 0;
    s.prev = null;
    return s;
  }
  function makeDraw(name) {
    var NS = A.BatteryDraws, Ctor = NS[name];
    if (!Ctor && NS && NS.list) {
      var L = NS.list();
      Ctor = L && L[DRAW_NAMES.indexOf(name)];
    }
    var e = Ctor ? new Ctor() : {
      draw: function() {
      },
      randomize: function() {
      },
      setParams: function() {
      },
      setSize: function() {
      },
      placeholder: true
    };
    e.className = name;
    if (e.compatMask === void 0)
      e.compatMask = DRAW_MASK[name] || 0;
    return e;
  }
  function setParams(e, dbl) {
    if (e.setParams)
      e.setParams(dbl);
    else
      for (var i = 0; i < 8; i++)
        e["dbl" + i] = dbl[i];
    if (e.map !== void 0)
      recalc(e);
  }
  function reset(e) {
    e.randomize();
    if (e.map !== void 0)
      recalc(e);
  }
  function lerpInto(out, o, a, ao, b, bo, t, x86) {
    if (x86) {
      for (var k = 0; k < 3; k++)
        out[o + k] = a[ao + k] + ((b[bo + k] - a[ao + k]) * t | 0);
      return;
    }
    for (var c = 0; c < 3; c++)
      out[o + c] = a[ao + c] + (F322(F322(b[bo + c] - a[ao + c]) * t) | 0);
  }
  var F322, INV19, RES_TABLE, SHIFT_NAMES, DRAW_NAMES, SHIFT_MASK, DRAW_MASK, NO_IDENTITY, BLUR_LUT, PRESETS3, BASE_NAMES,
  GROUPS, VARIANTS2, PRESET_NAMES4, LE, M_EVEN, WP, Preset, Frame, Battery;
  var init_battery = __esm({
    "upstream/visualizers/src/battery/index.ts": function() {
      init_ns();
      init_rand();
      init_warps();
      init_draws();
      init_draws_a();
      init_kernel();
      F322 = Math.fround;
      INV19 = 0.05263157894736842;
      RES_TABLE = [[256, 192], [384, 288], [512, 384]];
      SHIFT_NAMES = [
        "CLinearShift",
        "CLinearShift",
        "CThingusShift",
        "CZoomShift",
        "CRingSpinShift",
        "CStretchShift",
        "CTileShift",
        "CTrigShift",
        "CSinShimmerShift",
        "CEdgeFalloffShift",
        "CStarburstShift",
        "CSwirlShift",
        "CTrigStretchShift",
        "CTwirlocity",
        "CShiitake"
      ];
      DRAW_NAMES = [
        "CEdgeTrace",
        "CEdgeGradiant",
        "CCosEdgeGradiant",
        "CWaveEdge",
        "CSpectrumEdge",
        "CCircleWaveform",
        "CDotPlane",
        "CJDar",
        "CGalaxy",
        "CJiggyScribble"
      ];
      SHIFT_MASK = { CTileShift: 1 };
      DRAW_MASK = {
        CEdgeTrace: 1,
        CEdgeGradiant: 1,
        CCosEdgeGradiant: 1,
        CWaveEdge: 1,
        CSpectrumEdge: 1,
        CCircleWaveform: 2,
        CDotPlane: 2,
        CJDar: 2,
        CGalaxy: 2,
        CJiggyScribble: 2
      };
      NO_IDENTITY = { CEdgeFalloffShift: 1, CRingSpinShift: 1, CStretchShift: 1, CTrigStretchShift: 1, CZoomShift: 1 };
      BLUR_LUT = (function() {
        var decay = new Uint8Array(256), j, s, v;
        for (j = 0; j < 256; j++) {
          v = j - 1;
          if (v < 1)
            v = 1;
          decay[j] = v < 255 ? v : 255;
        }
        var lut = new Uint8Array(1280);
        for (s = 0; s < 1280; s++) {
          v = decay[s / 5 | 0] & 255;
          lut[s] = v === 0 ? 1 : v === 255 ? 254 : v;
        }
        return lut;
      })();
      PRESETS3 = [
        ["BrightSphere", 5700, "brightsphere", "CRingSpinShift", [-0.037548448704905, 0.762913906574249, 0, 0, 0, 0, 0, 0],
        [["CDotPlane", [37, 0, 0, 384.000015258789, 0, 0, 0, 0]]], [], 0, null],
        ["circledance", 5721, "dance of the freaky circles", "CTileShift", [0.0337656788527966, 0, 0, 0, 0, 0, 0, 0], [[
        "CEdgeTrace", [55, 0, 0, 0, 0, 0, 0, 0]]], [["CCircleWaveform", [1, 2, 0.643847492279012, 0, 0, 0, 0, 0]]], 1, "\
121403 EFDDAF EDFAE9 > 06111A 3C1C87 8C22A3 BC8DF0 EBF1F1 / 152/153"],
        ["cominatya", 5701, "cominatcha", "CStretchShift", [0.0435239728506501, 0.154408398550004, 0, 0, 0, 0, 0, 0], [[
        "CJiggyScribble", [80, 227, 456, 11, 0, 0, 0, 0]]], [], 1, "1F041B E4F7E8"],
        ["cottonstar", 5705, "cottonstar", "CStarburstShift", [0.0282921845583943, 0.14029969163239, 32, 0, 0, 0, 0, 0],
        [["CEdgeGradiant", [0, 0, 0, 0, 0, 0, 0, 0]], ["CDotPlane", [31, 3, 0, 384.000015258789, 0, 0, 0, 0]]], [], 0, null],
        ["dandelionaid", 5702, "dandelionaid", "CStarburstShift", [-0.0373287154336082, 0.229520554002374, 26, 0, 0, 0, 0,
        0], [["CJiggyScribble", [30, 75, 479, 16, 0, 0, 0, 0]]], [["CJDar", [82, 3, 1, 16, 0.7027070033364, 0, 100, 0]]],
        1, "0B150C 420438 27A288 6ABB91 F2F6F8"],
        ["DrowningFlower", 5703, "drinkdeep", "CShiitake", [7.52317880000919, 0.00704214565301892, 0.0218924530784406, 2,
        0, 0, 0, 0], [["CSpectrumEdge", [7, 16, 7, 0, 0, 0, 0, 0]]], [["CJiggyScribble", [39, 134, 428, 11, 0, 0, 0, 0]]],
        1, "090009 0262FA AFE0C3 E6EAEB EFFAE1"],
        ["EletriArnation", 5704, "eletriarnation", "CStarburstShift", [-0.0270867035103843, 0.0415936765260994, 22, 1, 0,
        0, 0, 0], [["CJiggyScribble", [101, 222, 666, 19, 0, 0, 0, 0]]], [["CJDar", [9, 0, 0, 8, 1.10129399597645, 1, 100,
        0]]], 1, "141F01 E5F1E7"],
        ["eventhorizon", 5708, "event horizon", "CShiitake", [7.69203772087771, 0.130502610039042, 558488731732879e-18, 1,
        0, 0, 0, 0], [["CSpectrumEdge", [159, 59, 0, 0, 0, 0, 0, 0]]], [["CDotPlane", [24, 2, 0, 384, 0, 0, 0, 0]]], 0, null],
        ["Geeks Kick ASCII", 5723, "hizodge", "CShiitake", [0.943723866716027, 0.0601674404976449, 0.00662862035078735, 3,
        0, 0, 0, 0], [["CCosEdgeGradiant", [0.0097891174793886, 0, 0, 0, 0, 0, 0, 0]]], [["CJDar", [76, 3, 0, 8, 1.40663168299943,
        0, 100, 0]]], 1, "E7E3E9 278268 031915"],
        ["gemstone matrix", 5706, "gemstonematrix", "CTileShift", [0.100997955165803, 0, 0, 0, 0, 0, 0, 0], [["CJDar", [
        68, 3, 0, 32, 0.727060773875564, 0, 100, 0]]], [], 1, "110600 2DEB44 36F054 1BE9E8 F3F0F8"],
        ["GrooveSwirl", 5707, "sepiaswirl", "CShiitake", [3.65889461524785, 0.00247361957587322, 0.017259743275266, 1, 0,
        0, 0, 0], [["CEdgeGradiant", [0, 0, 0, 0, 0, 0, 0, 0]]], [["CCircleWaveform", [1, 1, 0.59098332811329, 0, 0, 0, 0,
        0]]], 1, "E3EBFB C76C2E 1C081C"],
        ["illuminator", 5709, "illuminator", "CRingSpinShift", [0.0281029697969998, 0.38616901114583, 0, 0, 0, 0, 0, 0],
        [["CEdgeTrace", [41, 0, 0, 0, 0, 0, 0, 0]]], [["CCircleWaveform", [2, 2, 0.292255938366291, 0, 0, 0, 0, 0]]], 0,
        null],
        ["ISeeTheTruth", 5710, "i see the truth", "CShiitake", [0.943723866716027, 0.0601674404976449, 0.00662862035078735,
        3, 0, 0, 0, 0], [["CJiggyScribble", [70, 200, 1205, 18, 0, 0, 0, 0]]], [], 1, "161103 15FC07 4B44A2 C2CF4C F0E7F\
0"],
        ["kaleidoscope", 5711, "kaleidovision", "CRingSpinShift", [-0.0497924748777222, 0.209820856153965, 0, 0, 0, 0, 0,
        0], [["CDotPlane", [33, 5, 0, 384.000015258789, 0, 0, 0, 0]]], [["CCircleWaveform", [1, 2, 0.453448607971712, 0,
        0, 0, 0, 0]]], 0, null],
        ["khemicalnova", 5724, "chemicalnova", "CStarburstShift", [-0.0390469075411097, 0.169341105222702, 2, 0, 0, 0, 0,
        0], [["CEdgeGradiant", [0, 0, 0, 0, 0, 0, 0, 0]]], [["CCircleWaveform", [1, 1, 0.437554567619842, 0, 0, 0, 0, 0]],
        ["CJDar", [84, 0.761241512943963, 0.616034439222392, 14, 0, 0, 100, 0]]], 1, "1A1D00 2707A5 488428 D87A15 EF0C9D\
 6C9BC3 5E90E1 D2E14E D4D487 FAE2E9"],
        ["Lotus", 5713, "lotus", "CStarburstShift", [0.0104510636694888, 0.0136875514872372, 30, 0, 0, 0, 0, 0], [["CEdg\
eTrace", [55, 0, 0, 0, 0, 0, 0, 0]]], [["CDotPlane", [30, 6, 0, 384.000015258789, 0, 0, 0, 0]]], 1, "11140B E2F8FD > 030\
211 AB2C97 E6E0ED / 178/179"],
        ["Nerds Are Cool", 5712, "green is not your enemy", "CShiitake", [5.93462934624404, 0.106945695965418, 0.0258461260362882,
        2, 0, 0, 0, 0], [["CWaveEdge", [1, 0, 0, 0, 0, 0, 0, 0]]], [["CJiggyScribble", [37, 166, 736, 19, 0, 0, 0, 0]]],
        1, "161103 15FC07 4B44A2 C2CF4C F0E7F0"],
        ["relativelycalm", 5714, "relatively calm", "CTwirlocity", [11, 0.0227790163780411, 8, 0, 0, 0, 0, 0], [["CSpect\
rumEdge", [4, 14, 6, 0, 0, 0, 0, 0]], ["CJDar", [92, 1, 0, 4, 1.07506333782809, 0, 0, 0]]], [["CDotPlane", [45, 0, 0, 384,
        0, 0, 0, 0]]], 1, "000007 0F0000 3BACAA E5A5FB E4FAE5 > 050E05 1496B6 0FC39B E7F7F3 / 248/249 > 0B111E B66FCB F8\
F4ED / 97/207"],
        ["sleepyspray", 5715, "sleepyspray", "CLinearShift", [-1, -3, 0, 0, 0, 0, 0, 0], [], [["CDotPlane", [45, 0, 0, 384.000015258789,
        0, 0, 0, 0]]], 0, null],
        ["Smoke or Water", 5716, "smoke or water?", "CSwirlShift", [-0.0440031135492491, 5, -5, 0, 0, 0, 0, 0], [["CJDar",
        [88, 3, 1, 32, 0.727060773875564, 0, 100, 0]]], [], 1, "0D001E EBEEE1"],
        ["SpidersLastMoment", 5718, "spider's last moment...", "CShiitake", [5.93462934624404, 0.106945695965418, 0.0258461260362882,
        2, 0, 0, 0, 0], [], [["CJDar", [88, 3, 0, 32, 0.727060773875564, 1, 100, 0]]], 1, "161103 15FC07 4B44A2 C2CF4C F\
0E7F0"],
        ["strawberryaid", 5719, "strawberryaid", "CStretchShift", [-0.0370937228953403, 0.142158268990143, 0, 0, 0, 0, 0,
        0], [["CCosEdgeGradiant", [0.0806421126438045, 0, 0, 0, 0, 0, 0, 0]]], [["CCircleWaveform", [1, 1, 0.584977285713585,
        0, 0, 0, 0, 0]], ["CJDar", [94, 1, 0, 8, 1.19339885832127, 0, 0, 0]]], 1, "6A7968 A13A5D A8B5A4 869597 > 071008 \
A40119 F6DDE0 E6F7F5 / 88/89"],
        ["the world", 5720, "the world", "CShiitake", [-0.348063600573748, 0.130804621736227, 0.0215704828190601, 1, 0, 0,
        0, 0], [["CSpectrumEdge", [214, 106, 0, 0, 0, 0, 0, 0]], ["CCircleWaveform", [0, 2, 0.522280057354732, 0, 0, 0, 0,
        0]], ["CDotPlane", [46, 1, 0, 384, 0, 0, 0, 0]]], [], 1, "5D5894 838242 555A41 635980 BC7738 6A4646 769E81 4036B\
B 588267 636166 > 1A1510 F7E8EC / 65/66"],
        ["tornado", 5722, "my tornado is resting", "CSwirlShift", [0.0251609854424147, 0, -10, 0, 0, 0, 0, 0], [["CCircl\
eWaveform", [3, 1, 0.489063709912248, 0, 0, 0, 0, 0]]], [], 0, null],
        ["what is an egab", 5717, "back to the groove", "CSwirlShift", [-0.0480376605583379, 3, -4, 0, 0, 0, 0, 0], [], [
        ["CJDar", [75, 3, 0, 9, 1.40663168299943, 0, 100, 0]], ["CDotPlane", [38, 0, 0, 384.000015258789, 0, 0, 0, 0]]],
        0, null]
      ];
      BASE_NAMES = ["Randomization"].concat(PRESETS3.map(function(p) {
        return p[2];
      }));
      GROUPS = [
        "8|9|10|11",
        "8|9-10|11",
        "8|9|10|11",
        "8|9-11",
        "8|9-10|11",
        "8-10|11",
        "8|9-11",
        "8-10|11",
        "8|9-10|11",
        "8-10|11",
        "8-10|11",
        "8|9|10|11",
        "8|9|10|11",
        "8|9-11",
        "8|9|10|11",
        "8-9|10|11",
        "8|9-10|11",
        "8|9-11",
        "8-10|11",
        "8|9-10|11",
        "8-10|11",
        "8-10|11",
        "8-9|10|11",
        "8|9|10|11",
        "8-9|10|11",
        "8-10|11"
      ];
      VARIANTS2 = [];
      PRESET_NAMES4 = BASE_NAMES.slice();
      [8, 9, 10, 11].forEach(function(b) {
        GROUPS.forEach(function(g, i) {
          g.split("|").forEach(function(v) {
            if (parseInt(v, 10) === b) {
              VARIANTS2.push([i, b]);
              PRESET_NAMES4.push(BASE_NAMES[i] + " (WMP " + v + ")");
            }
          });
        });
      });
      LE = new Uint8Array(new Uint32Array([1]).buffer)[0] === 1;
      M_EVEN = 16711935;
      WP = { x: 0, y: 0 };
      Preset = (function() {
        function Preset2(eng, data, build) {
          this.eng = eng;
          this.build = build || 12;
          this.data = data || null;
          this.shift = null;
          this.movementCurrent = null;
          this.movementNext = null;
          this.pre = [];
          this.post = [];
          this.w = 0;
          this.h = 0;
          this.autoEffects = !data;
          this.autoMovement = !data;
          this.effectsTimer = 0;
          this.movementTimer = 0;
          this.paused = false;
          this.naming = false;
        }
        Preset2.prototype.setSize = function(w, h) {
          this.w = w;
          this.h = h;
          this.naming = false;
          this.paused = false;
        };
        Preset2.prototype.activate = function() {
          this.w = this.h = 0;
          this.effectsTimer = this.movementTimer = 0;
          if (this.data)
            this.loadPreset();
        };
        Preset2.prototype.deactivate = function() {
          if (!this.autoMovement)
            return;
          this.shift = null;
          this.movementCurrent = null;
          this.movementNext = null;
        };
        Preset2.prototype.loadPreset = function() {
          var eng = this.eng, d = this.data, i, e;
          this.pre.length = 0;
          this.post.length = 0;
          for (i = 0; i < d[5].length; i++) {
            e = eng.drawByName[d[5][i][0]];
            if (e) {
              setParams(e, d[5][i][1]);
              this.pre.push(e);
            }
          }
          for (i = 0; i < d[6].length; i++) {
            e = eng.drawByName[d[6][i][0]];
            if (e) {
              setParams(e, d[6][i][1]);
              this.post.push(e);
            }
          }
          var s = eng.shiftByName[d[3]];
          if (s) {
            setParams(s, d[4]);
            this.movementCurrent = s;
            this.shift = s;
          } else
            this.scheduleMovement();
          eng.palettePaused = d[7] !== 0;
          if (eng.palettePaused) {
            eng.TO.set(d[8] ? presetPalette(d[8]) : eng.LIVE);
            eng.paletteChangeRequested = true;
          }
        };
        Preset2.prototype.scheduleMovement = function() {
          var m = this.h / 3 | 0;
          this.movementTimer = A.rand() % 390 + (m > 60 ? m : 60);
          this.randomizeMovement();
        };
        Preset2.prototype.scheduleEffects = function() {
          this.effectsTimer = A.rand() % 310 + 90;
          this.randomizeEffects();
        };
        Preset2.prototype.randomizeMovement = function() {
          var eng = this.eng, reg = eng.shifts, n = reg.length;
          if (this.movementCurrent)
            allocMaps(this.movementCurrent, 0, 0, 0);
          var B = this.movementNext;
          this.movementNext = null;
          this.movementCurrent = B;
          this.shift = B;
          if (n <= 0)
            return;
          var C;
          do {
            C = reg[A.rand() % n];
            this.movementNext = C;
          } while (C === this.movementCurrent && n > 1);
          if (C) {
            allocMaps(C, eng.w, eng.h, eng.transitions);
            reset(C);
          }
          if (this.movementCurrent === null)
            this.randomizeMovement();
          else if (this.movementNext)
            this.movementNext.prev = this.movementCurrent;
        };
        Preset2.prototype.randomizeEffects = function() {
          var reg = this.eng.draws, n = reg.length, e;
          this.pre.length = 0;
          this.post.length = 0;
          var k = A.rand() % 2;
          while (k > 0) {
            e = reg[A.rand() % n];
            if (e.compatMask & 1) {
              reset(e);
              this.pre.push(e);
              k--;
            }
          }
          var m = ((A.rand() % 4 + 1) / 4 | 0) + 1;
          while (m > 0) {
            e = reg[A.rand() % n];
            if (e.compatMask & 2) {
              reset(e);
              var toPre = (A.rand() & 1) !== 0;
              (toPre ? this.pre : this.post).push(e);
              m--;
            }
          }
        };
        Preset2.prototype.render = function(L) {
          if (!this.paused && !this.naming) {
            this.movementTimer--;
            this.effectsTimer--;
          }
          if (this.autoMovement && this.movementTimer <= 0)
            this.scheduleMovement();
          if (this.autoEffects && this.effectsTimer <= 0)
            this.scheduleEffects();
          if (this.movementNext)
            buildRows(this.movementNext);
          this.renderChain(L);
        };
        Preset2.prototype.renderChain = function(L) {
          var eng = this.eng, i, e;
          var mask = this.movementCurrent ? this.movementCurrent.compatMask : 0;
          var ctx = eng.dctx;
          ctx.level = L;
          ctx.frame = eng.frame;
          ctx.pre = true;
          ctx.buf = eng.front;
          for (i = 0; i < this.pre.length; i++) {
            e = this.pre[i];
            if ((mask & e.compatMask) === 0)
              e.draw(ctx);
          }
          eng.applyWarp(this.shift);
          ctx.pre = false;
          ctx.buf = eng.front;
          for (i = 0; i < this.post.length; i++)
            this.post[i].draw(ctx);
          eng.swap();
          blur(eng.back, eng.front, eng.w, eng.h);
        };
        return Preset2;
      })();
      Frame = (function() {
        function Frame3(eng, w, h, out) {
          this.eng = eng;
          this.w = w;
          this.h = h;
          this.out = out;
          this.stale = false;
        }
        Object.defineProperty(Frame3.prototype, "px", {
          get: function() {
            if (this.stale) {
              this.stale = false;
              var px = this.out, pal = this.eng.LIVE32, src = this.eng.front, n = this.w * this.h;
              if (!paletteWasm(src, pal, px, n))
                for (var i = 0; i < n; i++)
                  px[i] = pal[src[i]];
            }
            return this.out;
          },
          enumerable: false,
          configurable: true
        });
        Object.defineProperty(Frame3.prototype, "idx", {
          get: function() {
            return this.stale ? this.eng.front : null;
          },
          enumerable: false,
          configurable: true
        });
        Object.defineProperty(Frame3.prototype, "pal", {
          get: function() {
            return this.eng.LIVE32;
          },
          enumerable: false,
          configurable: true
        });
        return Frame3;
      })();
      Battery = (function() {
        function Battery2(cfg) {
          cfg = cfg || {};
          this.options = Object.assign({ intended: false, fps: 60, backgroundColor: 0 }, cfg.options);
          var i;
          this.shifts = SHIFT_NAMES.map(makeShift);
          this.draws = DRAW_NAMES.map(makeDraw);
          this.shiftByName = {};
          this.drawByName = {};
          for (i = 0; i < this.shifts.length; i++)
            this.shiftByName[SHIFT_NAMES[i]] = this.shifts[i];
          for (i = 0; i < this.draws.length; i++)
            this.drawByName[DRAW_NAMES[i]] = this.draws[i];
          for (i = 0; i < this.shifts.length; i++)
            this.shifts[i].build = 12;
          for (i = 0; i < this.draws.length; i++)
            this.draws[i].build = 12;
          this.FROM = new Uint8Array(1024);
          this.LIVE = new Uint8Array(1024);
          this.TO = new Uint8Array(1024);
          for (i = 0; i < 256; i++)
            this.LIVE[i * 4 + 2] = i;
          this.LIVE32 = new Uint32Array(256);
          this.LIVE32[255] = 255;
          this.rebuildLive32();
          this.palettePaused = false;
          this.paletteAutoCycle = true;
          this.paletteChangeCountdown = 0;
          this.paletteChangeRequested = false;
          this.paletteFading = false;
          this.paletteDirty = false;
          this.paletteFadeLen = 0;
          this.paletteFadeCtr = 0;
          this.transitions = true;
          this.idleDecay = 0;
          this.presetChanged = false;
          this.frame = 0;
          this.swaps = 0;
          var self2 = this;
          this.presets = [];
          this.presets.push(new Preset(this, null));
          PRESETS3.forEach(function(d) {
            self2.presets.push(new Preset(self2, d));
          });
          VARIANTS2.forEach(function(v) {
            self2.presets.push(new Preset(self2, v[0] ? PRESETS3[v[0] - 1] : null, v[1]));
          });
          this.preset = 0;
          this.build = 12;
          this.dctx = { buf: null, w: 0, h: 0, level: null, frame: 0, pre: true, audio: {} };
          A.srand(Date.now() / 1e3 | 0);
          this.presets[0].activate();
          var res = RES_TABLE[cfg.resolution === void 0 ? 1 : cfg.resolution] || RES_TABLE[1];
          this.resize(cfg.width || res[0], cfg.height || res[1]);
          if (cfg.preset)
            this.setPreset(cfg.preset | 0);
        }
        Battery2.prototype.seed = function(n) {
          A.srand(n | 0);
          return this;
        };
        Battery2.prototype.resize = function(w, h) {
          this.w = Math.max(2, w | 0);
          this.h = Math.max(2, h | 0);
          if (this.surface)
            void this.surface.px;
          var ar = newArena2(this.w * this.h);
          this.front = ar ? ar.front : new Uint8Array(this.w * this.h);
          this.back = ar ? ar.back : new Uint8Array(this.w * this.h);
          this.surface = new Frame(this, this.w, this.h, ar ? ar.px : new Uint32Array(this.w * this.h));
          this.dctx.w = this.w;
          this.dctx.h = this.h;
          for (var i = 0; i < this.presets.length; i++)
            this.presets[i].setSize(this.w, this.h);
          for (i = 0; i < this.draws.length; i++)
            this.draws[i].setSize(this.w, this.h);
          this.last = this.surface;
          this.allocPending = true;
        };
        Battery2.prototype.swap = function() {
          var t = this.front;
          this.front = this.back;
          this.back = t;
          this.swaps++;
        };
        Battery2.prototype.applyWarp = function(s) {
          if (!s)
            return;
          ensureMap(s, this.w, this.h);
          if (!s.map)
            return;
          this.swap();
          var m = selectMap(s), dst = this.front, src = this.back, n = this.w * this.h;
          for (var i = 0; i < n; i++)
            dst[i] = src[m[i]];
        };
        Battery2.prototype.rebuildLive32 = function() {
          var L = this.LIVE, p = this.LIVE32;
          for (var i = 0; i < 255; i++)
            p[i] = L[i * 4] << 16 | L[i * 4 + 1] << 8 | L[i * 4 + 2];
        };
        Battery2.prototype.gradient = function(start, end, key, j) {
          if (start > end)
            return;
          var span = F322(end - start + 1), TO = this.TO;
          for (var i = start; i <= end; i++)
            lerpInto(TO, i * 4, key, j * 3, key, (j + 1) * 3, F322(F322(i - start) / span), this.build !== 12);
        };
        Battery2.prototype.buildPalette = function(fadeFrames, nKeys, key) {
          if (nKeys <= 1)
            return;
          var start = 0;
          for (var j = 0; j < nKeys - 1; j++) {
            var end = start + (256 / (nKeys - 1) | 0);
            if (j === nKeys - 2)
              end = 255;
            this.gradient(start, end, key, j);
            start = end;
          }
          this.FROM.set(this.LIVE);
          this.paletteFadeLen = this.paletteFadeCtr = fadeFrames;
          this.paletteFading = true;
        };
        Battery2.prototype.newPalette = function() {
          var r1 = A.rand(), r2 = A.rand(), r3 = A.rand();
          var nKeys = r3 % (r1 % 10 !== 0 ? 4 : 10) + 2;
          var key = new Uint8Array(11 * 3), lum = new Int32Array(11), i, g, b, r;
          var x86 = this.build !== 12;
          if (x86) {
            b = A.rand() % 32;
            g = A.rand() % 32;
            r = A.rand() % 32;
          } else {
            g = A.rand() % 32;
            b = A.rand() % 32;
            r = A.rand() % 32;
          }
          key[0] = r;
          key[1] = g;
          key[2] = b;
          if (x86) {
            b = A.rand() % 32;
            g = A.rand() % 32;
            r = A.rand() % 32;
          } else {
            g = A.rand() % 32;
            b = A.rand() % 32;
            r = A.rand() % 32;
          }
          key[3] = ~r & 255;
          key[4] = ~g & 255;
          key[5] = ~b & 255;
          for (i = 2; i < nKeys; i++) {
            if (x86) {
              b = A.rand() % 256;
              g = A.rand() % 256;
              r = A.rand() % 256;
            } else {
              g = A.rand() % 256;
              b = A.rand() % 256;
              r = A.rand() % 256;
            }
            key[i * 3] = r;
            key[i * 3 + 1] = g;
            key[i * 3 + 2] = b;
          }
          for (i = 0; i < nKeys; i++)
            lum[i] = key[i * 3] + key[i * 3 + 1] + key[i * 3 + 2];
          var desc = r2 % 10 === 0, j, t;
          for (i = 0; i < nKeys - 1; i++) {
            for (j = i + 1; j < nKeys; j++) {
              if (desc ? lum[i] < lum[j] : lum[j] < lum[i]) {
                t = lum[i];
                lum[i] = lum[j];
                lum[j] = t;
                for (var c = 0; c < 3; c++) {
                  t = key[i * 3 + c];
                  key[i * 3 + c] = key[j * 3 + c];
                  key[j * 3 + c] = t;
                }
              }
            }
          }
          this.buildPalette(A.rand() % 250, nKeys, key);
        };
        Battery2.prototype.updatePalette = function() {
          if (this.paletteChangeRequested) {
            this.paletteChangeRequested = false;
            this.paletteDirty = true;
            this.FROM.set(this.LIVE);
            this.paletteFading = true;
            this.paletteFadeLen = this.paletteFadeCtr = 25;
          }
          if (!this.palettePaused || this.paletteDirty) {
            if (this.paletteFading) {
              var t = this.paletteFadeLen > 0 || this.build === 8 ? F322(F322(this.paletteFadeLen - this.paletteFadeCtr) /
              F322(this.paletteFadeLen)) : 1;
              var x86 = this.build !== 12;
              for (var i = 0; i < 256; i++)
                lerpInto(this.LIVE, i * 4, this.FROM, i * 4, this.TO, i * 4, t, x86);
              if (--this.paletteFadeCtr < 1) {
                this.paletteFading = this.paletteDirty = false;
                if (this.paletteAutoCycle)
                  this.paletteChangeCountdown = A.rand() % 600;
              }
              return true;
            }
            if (this.paletteAutoCycle && --this.paletteChangeCountdown < 1)
              this.newPalette();
          }
          return false;
        };
        Battery2.prototype.setPreset = function(n) {
          n = n | 0;
          if (n < 0 || n >= this.presets.length)
            return false;
          if (n === this.preset)
            return true;
          this.presets[this.preset].deactivate();
          this.preset = n;
          this.presetChanged = true;
          this.setBuild(this.presets[n].build);
          this.presets[n].activate();
          return true;
        };
        Battery2.prototype.setBuild = function(b) {
          if (b === this.build)
            return;
          this.build = b;
          var all = this.shifts.concat(this.draws);
          for (var i = 0; i < all.length; i++) {
            all[i].build = b;
            if (all[i].setBuild)
              all[i].setBuild(b);
          }
        };
        Battery2.prototype.render = function(L) {
          if (!L)
            return this.last;
          if (this.allocPending) {
            this.allocPending = false;
            for (var pi = 0; pi < this.presets.length; pi++)
              this.presets[pi].setSize(this.w, this.h);
            this.palettePaused = false;
          }
          switch (L.state) {
            case 0:
              if (this.idleDecay < 1) {
                this.surface.stale = false;
                this.surface.px.fill(this.LIVE32[1]);
                return this.last = this.surface;
              }
              this.swap();
              blur(this.back, this.front, this.w, this.h);
              this.idleDecay--;
              var w = this.w, h = this.h, f2 = this.front;
              line3(f2, w, h, 0, 0, w - 1, 0, 1);
              line3(f2, w, h, 0, h - 1, w - 1, h - 1, 1);
              line3(f2, w, h, 0, 0, 0, h - 1, 1);
              line3(f2, w, h, w - 1, 0, w - 1, h - 1, 1);
              break;
            case 1:
              return this.last;
            case 2:
              this.idleDecay = 300;
              this.frame++;
              if (this.updatePalette())
                this.rebuildLive32();
              this.presets[this.preset].render(L);
              break;
            default:
              return this.last;
          }
          this.presetChanged = false;
          this.surface.stale = true;
          return this.last = this.surface;
        };
        Battery2.prototype.debug = function() {
          var p = this.presets[this.preset];
          var names = function(a) {
            return a.map(function(e) {
              return e.className;
            }).join("+") || null;
          };
          var cur = p.movementCurrent, nxt = p.movementNext;
          return {
            engine: "Battery",
            preset: this.preset,
            presetName: PRESET_NAMES4[this.preset],
            build: this.build,
            size: this.w + "x" + this.h,
            frame: this.frame,
            swaps: this.swaps,
            movement: cur ? cur.className : null,
            movementNext: nxt ? nxt.className : null,
            movementTimer: p.movementTimer,
            effectsTimer: p.effectsTimer,
            auto: (p.autoMovement ? "M" : "-") + (p.autoEffects ? "E" : "-"),
            pre: names(p.pre),
            post: names(p.post),
            morph: cur ? cur.animIdx >= 18 ? "off" : cur.animIdx + "/18 hold " + cur.animHold : null,
            mapRows: nxt ? nxt.buildRow + "/" + nxt.mh : null,
            palette: (this.palettePaused ? "locked" : "cycling") + (this.paletteFading ? " fade " + (this.paletteFadeLen -
            this.paletteFadeCtr) + "/" + this.paletteFadeLen : " next in " + this.paletteChangeCountdown),
            placeholders: this.shifts.concat(this.draws).filter(function(e) {
              return e.placeholder;
            }).map(function(e) {
              return e.className;
            }).filter(function(v, i, a) {
              return a.indexOf(v) === i;
            })
          };
        };
        Battery2.PRESET_NAMES = PRESET_NAMES4;
        Battery2.RESOLUTIONS = RES_TABLE;
        return Battery2;
      })();
      Battery.prototype.presetNames = PRESET_NAMES4;
      Battery.internals = {
        BLUR_LUT: BLUR_LUT,
        blur: blur,
        line: line3,
        allocMaps: allocMaps,
        buildRows: buildRows,
        selectMap: selectMap,
        ensureMap: ensureMap,
        storeMapPixel: storeMapPixel,
        recalc: recalc,
        presetPalette: presetPalette,
        PRESETS: PRESETS3,
        SHIFT_NAMES: SHIFT_NAMES,
        DRAW_NAMES: DRAW_NAMES,
        INV19: INV19
      };
      A.Battery = Battery;
    }
  });

  // upstream/visualizers/src/plenoptic/surf.ts
  function circleTable() {
    if (CIRCLE)
      return CIRCLE;
    var t = new Float64Array(1025 * 4), sc = new Float64Array(4);
    for (var i = 0; i <= 1024; i++) {
      sincos87(i * 6.283185307179586 * 9765625e-10, sc);
      t.set(sc, i * 4);
    }
    return CIRCLE = t;
  }
  function ftol(v) {
    if (v > -2147483649 && v < 2147483648)
      return v | 0;
    if (!(v > -9223372036854776e3 && v < 9223372036854776e3))
      return 0;
    var t = Math.trunc(v);
    return t - Math.floor(t / 4294967296) * 4294967296 | 0;
  }
  function gradient(c0, c1, n) {
    var out = new Uint32Array(n);
    var B0 = c0 & 255, G0 = c0 >>> 8 & 255, R0 = c0 >>> 16 & 255, A0 = c0 >>> 24;
    var dR = ((c1 >>> 16 & 255) - R0) / n, dG = ((c1 >>> 8 & 255) - G0) / n;
    var dB = ((c1 & 255) - B0) / n, dA = ((c1 >>> 24) - A0) / n;
    var r = R0, g = G0, bl = B0, al = A0;
    for (var i = 0; i < n; i++) {
      out[i] = ((ftol(al) & 255) << 24 | (ftol(r) & 255) << 16 | (ftol(g) & 255) << 8 | ftol(bl) & 255) >>> 0;
      r += dR;
      g += dG;
      bl += dB;
      al += dA;
    }
    return out;
  }
  var CIRCLE, MUL, b, a, Surf;
  var init_surf = __esm({
    "upstream/visualizers/src/plenoptic/surf.ts": function() {
      init_x87();
      CIRCLE = null;
      MUL = new Uint8Array(65536);
      for (a = 0; a < 256; a++)
        for (b = 0; b < 256; b++)
          MUL[a * 256 + b] = a * b >> 8;
      Surf = (function() {
        function Surf2() {
          this.w = 0;
          this.h = 0;
          this.px = new Uint32Array(0);
          this.b = new Uint8Array(0);
          this.mode = 0;
          this.lutOn = false;
          this.lutB = 0;
          this.lutG = 0;
          this.lutR = 0;
          this.decay = 0;
        }
        Surf2.prototype.alloc = function(w, h) {
          this.w = w;
          this.h = h;
          this.px = new Uint32Array(w * h);
          this.b = new Uint8Array(this.px.buffer);
        };
        Surf2.prototype.reset = function() {
          this.mode = 0;
          this.lutOn = false;
          this.decay = 0;
        };
        Surf2.prototype.match = function(src) {
          if (this.w !== src.w || this.h !== src.h)
            this.alloc(src.w, src.h);
        };
        Surf2.prototype.setLut = function(c) {
          if ((c | 0) === 0) {
            this.lutOn = false;
            return;
          }
          this.lutB = c & 255;
          this.lutG = c >>> 8 & 255;
          this.lutR = c >>> 16 & 255;
          this.lutOn = true;
        };
        Surf2.prototype.fill = function(c) {
          this.px.fill(c >>> 0);
        };
        Surf2.prototype.plot = function(x, y, c) {
          var i = this.w * y + x;
          var m = this.mode;
          if (m === 0) {
            this.px[i] = c;
            return;
          }
          var b = this.b, o = i << 2, v;
          if (m === 1) {
            v = b[o] + (c & 255);
            b[o] = v > 255 ? 255 : v;
            v = b[o + 1] + (c >>> 8 & 255);
            b[o + 1] = v > 255 ? 255 : v;
            v = b[o + 2] + (c >>> 16 & 255);
            b[o + 2] = v > 255 ? 255 : v;
            v = b[o + 3] + (c >>> 24);
            b[o + 3] = v > 255 ? 255 : v;
          } else if (m === 2) {
            b[o] = b[o] + (c & 255) >> 1;
            b[o + 1] = b[o + 1] + (c >>> 8 & 255) >> 1;
            b[o + 2] = b[o + 2] + (c >>> 16 & 255) >> 1;
          }
        };
        Surf2.prototype.line = function(x0, y0, x1, y1, c) {
          var wm = this.w - 1, hm = this.h - 1;
          var X0 = ftol(x0 * wm), X1 = ftol(x1 * wm), Y0 = ftol(y0 * hm), Y1 = ftol(y1 * hm);
          var dx = X1 - X0, dy = Y1 - Y0;
          var ax = (dx < 0 ? -dx : dx) * 2, ay = (dy < 0 ? -dy : dy) * 2;
          var sx = dx >= 0 ? 1 : -1, sy = dy >= 0 ? 1 : -1;
          var x = X0, y = Y0, e;
          if (ax > ay) {
            e = ay - (ax >> 1);
            this.plot(x, y, c);
            while (x !== X1) {
              if (e >= 0) {
                y += sy;
                e -= ax;
              }
              x += sx;
              e += ay;
              this.plot(x, y, c);
            }
          } else {
            e = ax - (ay >> 1);
            this.plot(x, y, c);
            while (y !== Y1) {
              if (e >= 0) {
                x += sx;
                e -= ay;
              }
              y += sy;
              e += ax;
              this.plot(x, y, c);
            }
          }
        };
        Surf2.prototype.blur = function(dst) {
          var s = this.px, d = dst.px, w = this.w, dec = this.decay, D3 = dec | dec << 16, M3 = 16711935;
          var i = w + 1, end = i + (((this.h - 1) * w - 1) * 4 - (w + 1) * 4) / 4 | 0;
          for (; i < end; i++) {
            var u2 = s[i - w], n = s[i + w], l = s[i - 1], r = s[i + 1];
            var a = ((u2 & M3) + (n & M3) + (l & M3) + (r & M3) >>> 2 & M3 | 16777472) - D3;
            var b = ((u2 >>> 8 & M3) + (n >>> 8 & M3) + (l >>> 8 & M3) + (r >>> 8 & M3) >>> 2 & M3 | 16777472) - D3;
            a &= (a >>> 8 & 65537) * 255;
            b &= (b >>> 8 & 65537) * 255;
            d[i] = (a & M3 | (b & M3) << 8) >>> 0;
          }
        };
        Surf2.prototype.zoom = function(dst, z) {
          var w = this.w, h = this.h;
          var inv = 1 / z;
          var x0 = w / -2 | 0, x1 = w >> 1, y0 = h / -2 | 0, y1 = h >> 1;
          var step = ftol(inv * 2048);
          var fx = ftol(x0 * inv * 2048 + x1 * 2048) + 1024;
          var fy = ftol(y0 * inv * 2048 + y1 * 2048) + 1024;
          var s = this.px, d = dst.px, k = 0;
          for (var y = y0; y < y1; y++) {
            var row = (fy >> 11) * w, acc = fx;
            for (var x = x0; x < x1; x++) {
              d[k++] = s[row + (acc >> 11)];
              acc += step;
            }
            fy += step;
          }
        };
        Surf2.prototype.circleWave = function(cx, cy, r, wave, c) {
          var px = 0, py = 0, t = circleTable();
          for (var i = 0, k = 0; i <= 1024; i++, k += 4) {
            var rr = wave[i & 1023] * r * 390625e-8;
            var x = mulExt(rr, t[k + 2], t[k + 3]) + cx, y = mulExt(rr, t[k], t[k + 1]) + cy;
            if (i !== 0)
              this.line(px, py, x, y, c);
            px = x;
            py = y;
          }
        };
        Surf2.prototype.lineWave = function(cx, cy, w, h, wave, c) {
          var x0 = cx - w * 0.5, yo = cy * 0.5, px = 0, py = 0;
          for (var i = 0; i <= 1024; i++) {
            var x = i * 9765625e-10 * w + x0;
            var y = wave[i & 1023] * h * 390625e-8 + cy - yo;
            if (i !== 0)
              this.line(px, py, x, y, c);
            px = x;
            py = y;
          }
        };
        Surf2.prototype.vgrad = function(x, y0, y1, c0, c1, div) {
          if (y1 === y0)
            return;
          var dir = y1 >= y0 ? 1 : -1, d = y1 - y0;
          if (d < 0)
            d = -d;
          var R0 = c0 >>> 16 & 255, G0 = c0 >>> 8 & 255, B0 = c0 & 255;
          var r = R0, g = G0, bl = B0, dR, dG, dB;
          if (div) {
            var hd = d * 0.5;
            dR = ((c1 >>> 16 & 255) - R0) / hd;
            dG = ((c1 >>> 8 & 255) - G0) / hd;
            dB = ((c1 & 255) - B0) / hd;
          } else {
            var inv = 1 / (d * 0.5);
            dR = ((c1 >>> 16 & 255) - R0) * inv;
            dG = ((c1 >>> 8 & 255) - G0) * inv;
            dB = ((c1 & 255) - B0) * inv;
          }
          var a = (c1 & 255) - B0 < 0 ? 4278190080 : 0, y = y0, step = dir * 2;
          for (var n = d >> 1; n !== 0; n--) {
            this.plot(x, y, a | (ftol(r) & 255) << 16 | (ftol(g) & 255) << 8 | ftol(bl) & 255);
            y += step;
            r = dR + r;
            g = dG + g;
            bl = dB + bl;
          }
        };
        Surf2.prototype.spectrum = function(cx, cy, sw, sh, f0, f1, c0, c1, ver) {
          if (ver === void 0) {
            ver = 10;
          }
          var W5 = this.w, H = this.h, div = ver < 9;
          var ys = H * sh * (ver < 8 ? 48828125e-11 : 1953125e-9), fs = 2048 / (W5 * sw), half = sw * 0.5, wm = W5 - 1;
          var xl = ftol((cx - half) * wm), xr = ftol((half + cx) * wm), xc = ftol(wm * cx);
          var yc = ftol((H - 1) * cy), ycd = yc, x, k, d, a, b;
          for (x = xc, k = 0; x > xl; x--, k++) {
            d = f0[ftol(k * fs) + 1] * ys;
            a = ftol(ycd + d);
            b = ftol(ycd - d);
            if (a !== b) {
              this.vgrad(x, yc, a, c0, c1, div);
              this.vgrad(x, yc, b, c0, c1, div);
            }
          }
          for (x = xc, k = 0; x < xr; x++, k++) {
            d = f1[ftol(k * fs) + 1] * ys;
            a = ftol(ycd + d);
            b = ftol(ycd - d);
            if (a !== b) {
              this.vgrad(x, yc, a, c0, c1, div);
              this.vgrad(x, yc, b, c0, c1, div);
            }
          }
        };
        Surf2.prototype.blit = function(dst, x, y) {
          var top = ftol(dst.h * y), left = ftol(dst.w * x);
          var l = left > 0 ? left : 0, t = top > 0 ? top : 0;
          var r = left + this.w, bt = top + this.h;
          if (r > dst.w)
            r = dst.w;
          if (bt > dst.h)
            bt = dst.h;
          if (l >= r || t >= bt)
            return;
          var sw = this.w, dw = dst.w, m = this.mode;
          if (m === 0) {
            for (var row = t; row < bt; row++)
              dst.px.set(this.px.subarray((row - top) * sw + l - left, (row - top) * sw + r - left), row * dw + l);
            return;
          }
          if (m !== 1 && m !== 2)
            return;
          var sb = this.b, db = dst.b, v;
          var LB = this.lutB << 8, LG = this.lutG << 8, LR = this.lutR << 8, lut = m === 2 || this.lutOn;
          for (var row2 = t; row2 < bt; row2++) {
            var so = ((row2 - top) * sw + l - left) * 4, d0 = (row2 * dw + l) * 4, d1 = (row2 * dw + r) * 4;
            for (var o = d0; o < d1; o += 4, so += 4) {
              var b0 = sb[so], g0 = sb[so + 1], r0 = sb[so + 2];
              if (lut) {
                b0 = MUL[LB + b0];
                g0 = MUL[LG + g0];
                r0 = MUL[LR + r0];
              }
              if (m === 1) {
                v = db[o] + b0;
                db[o] = v > 255 ? 255 : v;
                v = db[o + 1] + g0;
                db[o + 1] = v > 255 ? 255 : v;
                v = db[o + 2] + r0;
                db[o + 2] = v > 255 ? 255 : v;
              } else {
                db[o] = b0 + db[o] >> 1;
                db[o + 1] = g0 + db[o + 1] >> 1;
                db[o + 2] = r0 + db[o + 2] >> 1;
              }
            }
          }
        };
        Surf2.prototype.radial = function() {
          var w = this.w, h = this.h, cx = w / 2 | 0, cy = h / 2 | 0;
          this.fill(0);
          var rmin = cx < cy ? cx : cy;
          for (var i = 0, xi = -cx; i < w; i++, xi++) {
            for (var j = 0, yj = -cy; j < h; j++, yj++) {
              var q = Math.sqrt(yj * yj + xi * xi) / rmin;
              if (q <= 1) {
                var v = ftol(255 - q * 255) & 255;
                this.plot(i, j, v | v << 8 | v << 16);
              }
            }
          }
        };
        return Surf2;
      })();
    }
  });

  // upstream/visualizers/src/plenoptic/particles.ts
  function normalize(a, o, div) {
    var x = a[o], y = a[o + 1], z = a[o + 2];
    var len = Math.sqrt(x * x + y * y + z * z);
    if (div) {
      a[o] = x / len;
      a[o + 1] = y / len;
      a[o + 2] = z / len;
      return;
    }
    var inv = 1 / len;
    a[o] = inv * x;
    a[o + 1] = inv * y;
    a[o + 2] = inv * z;
  }
  function length3(a, o) {
    var x = a[o], y = a[o + 1], z = a[o + 2];
    return Math.sqrt(x * x + y * y + z * z);
  }
  function scale3(a, o, s) {
    a[o] = s * a[o];
    a[o + 1] = s * a[o + 1];
    a[o + 2] = s * a[o + 2];
  }
  function rotate(m, o, ax, ay, az, old) {
    sincos87(ax, SC1);
    sincos87(ay, SC22);
    sincos87(az, SC32);
    var saH = SC1[0], saL = SC1[1], caH = SC1[2], caL = SC1[3];
    var sbH = SC22[0], sbL = SC22[1], cbH = SC22[2], cbL = SC22[3];
    var scH = SC32[0], scL = SC32[1], ccH = SC32[2], ccL = SC32[3];
    var sa = saH + saL, sb = sbH + sbL, sc = scH + scL, cb = cbH + cbL, cc = ccH + ccL;
    for (var r = 0; r < 3; r++, o += 4) {
      var m0 = m[o], m1 = m[o + 1], m2 = m[o + 2], n2, n1, z, n0;
      if (old) {
        n2 = mulExt(m2, caH, caL) + m1 * sa;
        n1 = mulExt(m1, caH, caL) - m2 * sa;
        z = mulExt(n2, cbH, cbL) + m0 * sb * -1;
        n0 = mulExt(m0, cbH, cbL) + n2 * sb;
        m[o] = mulExt(n0, ccH, ccL) - n1 * sc;
        m[o + 1] = mulExt(n1, ccH, ccL) + n0 * sc;
      } else {
        n2 = mulExt(m2, caH, caL) + mulExt(m1, saH, saL);
        n1 = mulExt(m1, caH, caL) - mulExt(m2, saH, saL);
        z = n2 * cb + mulExt(m0, sbH, sbL) * -1;
        n0 = m0 * cb + mulExt(n2, sbH, sbL);
        m[o] = cc * n0 - n1 * sc;
        m[o + 1] = n1 * cc + n0 * sc;
      }
      m[o + 2] = z;
    }
  }
  function mulVec(m, v) {
    var x = v[0], y = v[1], z = v[2];
    v[2] = m[10] * z + m[8] * x + m[9] * y + m[11];
    v[1] = m[6] * z + m[4] * x + m[5] * y + m[7];
    v[0] = m[2] * z + m[1] * y + x * m[0] + m[3];
  }
  function mulVecOld(m, v) {
    var x = v[0], y = v[1], z = v[2];
    v[0] = m[1] * y + m[2] * z + x * m[0] + m[3];
    v[1] = m[5] * y + m[4] * x + m[6] * z + m[7];
    v[2] = m[9] * y + m[8] * x + m[10] * z + m[11];
  }
  var P_SIZE, PX, PY, PZ, VX, VY, VZ, AX, AY, AZ, AGE, LIFE, PList, SC1, SC22, SC32, Camera;
  var init_particles = __esm({
    "upstream/visualizers/src/plenoptic/particles.ts": function() {
      init_x87();
      P_SIZE = 11;
      PX = 0;
      PY = 1;
      PZ = 2;
      VX = 3;
      VY = 4;
      VZ = 5;
      AX = 6;
      AY = 7;
      AZ = 8;
      AGE = 9;
      LIFE = 10;
      PList = (function() {
        function PList2() {
          this.a = new Float64Array(0);
          this.count = 0;
          this.cap = 0;
        }
        PList2.prototype.reserve = function(n) {
          this.a = new Float64Array(n * P_SIZE);
          this.count = 0;
          this.cap = n;
        };
        PList2.prototype.add = function(p) {
          if (this.count === this.cap)
            return;
          this.a.set(p, this.count * P_SIZE);
          this.count++;
        };
        PList2.prototype.remove = function(i) {
          var n = this.count;
          if (i >= n || n === 0)
            return;
          if (i !== n - 1)
            this.a.copyWithin(i * P_SIZE, (n - 1) * P_SIZE, n * P_SIZE);
          this.count--;
        };
        PList2.prototype.step = function(dt) {
          var a = this.a;
          for (var i = this.count; i-- > 0; ) {
            var o = i * P_SIZE;
            a[o + AGE] = dt + a[o + AGE];
            var tx = dt * a[o + AX], ty = dt * a[o + AY], tz = dt * a[o + AZ];
            a[o + VX] = tx + a[o + VX];
            a[o + VY] = ty + a[o + VY];
            a[o + VZ] = tz + a[o + VZ];
            tx = dt * a[o + VX];
            ty = dt * a[o + VY];
            tz = dt * a[o + VZ];
            a[o + PX] = tx + a[o + PX];
            a[o + PY] = ty + a[o + PY];
            a[o + PZ] = tz + a[o + PZ];
            if (a[o + AGE] > a[o + LIFE])
              this.remove(i);
          }
        };
        PList2.prototype.cull = function(n) {
          var free = this.cap - this.count >>> 0;
          if (free >= n >>> 0)
            return;
          var need = this.count - this.cap + n | 0, a = this.a;
          while (need !== 0) {
            if (this.count === 0)
              return;
            var max = 0, i;
            for (i = 0; i < this.count; i++) {
              var g = a[i * P_SIZE + AGE];
              if (g > max)
                max = g;
            }
            for (i = 0; i < this.count; ) {
              if (a[i * P_SIZE + AGE] === max) {
                this.remove(i);
                if (need !== 0)
                  need--;
              } else
                i++;
            }
          }
        };
        PList2.prototype.bounce = function(i, b) {
          var a = this.a, o = i * P_SIZE;
          if (length3(a, o + VX) < 0.01 && Math.abs(a[o + PY] - b) < 0.1) {
            a[o + VX] = 0;
            a[o + VY] = 0;
            a[o + VZ] = 0;
          }
          if (a[o + PY] > b) {
            a[o + PY] = b + b - a[o + PY];
            a[o + VY] = -a[o + VY];
            scale3(a, o + VX, 0.5);
          }
        };
        return PList2;
      })();
      SC1 = new Float64Array(4);
      SC22 = new Float64Array(4);
      SC32 = new Float64Array(4);
      Camera = (function() {
        function Camera2() {
          this.P = new Float64Array(16);
          this.V = new Float64Array(16);
          this.eye = new Float64Array(3);
          this.off = new Float64Array(3);
          this.ox = 0.5;
          this.sx = 1;
          this.oy = 0;
          this.sy = 1;
          this.t = new Float64Array(3);
          this.out = new Float64Array(3);
          this.old = false;
        }
        Camera2.prototype.setViewport = function(w, h) {
          var P3 = this.P, V = this.V;
          P3.fill(0);
          P3[0] = Math.tan(1.2000000476837158);
          P3[5] = Math.tan(1.0499999523162842);
          P3[10] = 1.0344827586206897;
          P3[11] = -1.0344827586206897;
          P3[14] = 1;
          V.fill(0);
          V[0] = V[5] = V[10] = V[15] = 1;
          this.ox = w * 0.5;
          this.sx = w * 0.5;
          this.oy = h * 0.5;
          this.sy = h * 0.5;
        };
        Camera2.prototype.project = function(px, py, pz) {
          var t = this.t, o = this.out;
          t[0] = this.off[0] + px;
          t[1] = this.off[1] + py;
          t[2] = this.off[2] + pz;
          var mul2 = this.old ? mulVecOld : mulVec;
          mul2(this.V, t);
          t[0] = t[0] - this.eye[0];
          t[1] = t[1] - this.eye[1];
          t[2] = t[2] - this.eye[2];
          mul2(this.P, t);
          var x = t[0], y = t[1], z = t[2];
          if (z !== 0) {
            if (this.old) {
              x = x / z;
              y = y / z;
            } else {
              var inv = 1 / z;
              x = x * inv;
              y = inv * y;
            }
          }
          o[0] = x * this.sx + this.ox;
          o[1] = y * this.sy + this.oy;
          o[2] = z;
          return o;
        };
        return Camera2;
      })();
    }
  });

  // upstream/visualizers/src/plenoptic/index.ts
  var plenoptic_exports = {};
  __export(plenoptic_exports, {
    Frame: function() {
      return Frame2;
    },
    Plenoptic: function() {
      return Plenoptic;
    }
  });
  function rnd() {
    return A.rand() * 3051850947599719e-20 - 0.5;
  }
  var __extends5, __spreadArray, DLL_NAMES, PRESETS4, PRESET_NAMES5, RESOLUTIONS2, Frame2, Effect2, Border, SmokeyCircles,
  SmokeyLines, Vox, Particles, SC6, Flame, Fountain, Spyro, Plenoptic;
  var init_plenoptic = __esm({
    "upstream/visualizers/src/plenoptic/index.ts": function() {
      init_ns();
      init_rand();
      init_surf();
      init_x87();
      init_particles();
      __extends5 = /* @__PURE__ */ (function() {
        var extendStatics = function(d, b) {
          extendStatics = Object.setPrototypeOf || { __proto__: [] } instanceof Array && function(d2, b2) {
            d2.__proto__ = b2;
          } || function(d2, b2) {
            for (var p in b2) if (Object.prototype.hasOwnProperty.call(b2, p)) d2[p] = b2[p];
          };
          return extendStatics(d, b);
        };
        return function(d, b) {
          if (typeof b !== "function" && b !== null)
            throw new TypeError("Class extends value " + String(b) + " is not a constructor or null");
          extendStatics(d, b);
          function __() {
            this.constructor = d;
          }
          d.prototype = b === null ? Object.create(b) : (__.prototype = b.prototype, new __());
        };
      })();
      __spreadArray = function(to, from, pack) {
        if (pack || arguments.length === 2) for (var i = 0, l = from.length, ar; i < l; i++) {
          if (ar || !(i in from)) {
            if (!ar) ar = Array.prototype.slice.call(from, 0, i);
            ar[i] = from[i];
          }
        }
        return to.concat(ar || Array.prototype.slice.call(from));
      };
      DLL_NAMES = ["Random", "Smokey Circles", "Smokey Lines", "Vox", "Flame", "Fountain", "Spyro"];
      PRESETS4 = __spreadArray(__spreadArray(__spreadArray([], DLL_NAMES.map(function(_, dll) {
        return { dll: dll, ver: 0 };
      }), true), [
        { dll: 0, ver: 8 },
        { dll: 6, ver: 8 }
      ], false), DLL_NAMES.map(function(_, dll) {
        return { dll: dll, ver: 7 };
      }), true);
      PRESET_NAMES5 = PRESETS4.map(function(p, i) {
        return i < 7 ? DLL_NAMES[p.dll] : DLL_NAMES[p.dll] + " (WMP " + p.ver + ")";
      });
      RESOLUTIONS2 = [[256, 192], [320, 200], [320, 240], [384, 288], [512, 384], [640, 480]];
      Frame2 = (function() {
        function Frame3() {
          this.wave0 = new Uint8Array(1024);
          this.wave1 = new Uint8Array(1024);
          this.freq0 = new Uint8Array(1024);
          this.freq1 = new Uint8Array(1024);
          this.state = 0;
          this.W = 256;
          this.H = 192;
          this.ver = 10;
          this.dt = 0;
          this.rms = 0;
          this.beat = false;
          this.prev = 0;
          this.rising = false;
          this.peak = 0;
          this.low = 0;
        }
        Frame3.prototype.detect = function() {
          var s = 0, w0 = this.wave0, w1 = this.wave1;
          for (var i = 0; i < 1024; i++) {
            var a = w1[i] - 128, b = w0[i] - 128;
            s = a * a + (b * b + s);
          }
          this.rms = Math.sqrt(s * 48828125e-11);
          var v = ftol(this.rms), turned = false;
          if (v - this.prev > 0) {
            if (!this.rising) {
              turned = true;
              this.low = this.prev;
            }
            this.rising = true;
          } else {
            if (this.rising) {
              turned = true;
              this.peak = this.prev;
            }
            this.rising = false;
          }
          this.beat = turned && !this.rising && this.peak - this.low > this.low + this.low;
          this.prev = v;
        };
        return Frame3;
      })();
      Effect2 = (function() {
        function Effect3(f2) {
          this.f = f2;
          this.inited = false;
          this.t = 0;
        }
        Effect3.prototype.run = function(s) {
          if (!this.inited) {
            this.init();
            this.t = 0;
          }
          this.draw(s);
          this.t = this.f.dt + this.t;
        };
        return Effect3;
      })();
      Border = (function(_super) {
        __extends5(Border2, _super);
        function Border2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        Border2.prototype.init = function() {
          this.inited = true;
        };
        Border2.prototype.draw = function(s) {
          var c = 4278190080 | 0;
          s.line(0, 0, 1, 0, c);
          s.line(1, 0, 1, 1, c);
          s.line(1, 1, 0, 1, c);
          s.line(0, 1, 0, 0, c);
        };
        return Border2;
      })(Effect2);
      SmokeyCircles = (function(_super) {
        __extends5(SmokeyCircles2, _super);
        function SmokeyCircles2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.tmp = new Surf();
          _this.period = 120;
          _this.colA = new Uint32Array(1024);
          _this.colB = new Uint32Array(1024);
          return _this;
        }
        SmokeyCircles2.prototype.init = function() {
          this.colA.set(gradient(4278190335, 4294967040, 512), 0);
          this.colA.set(gradient(4294967040, 4278190335, 512), 512);
          this.colB.set(gradient(4278255360, 4294942720, 512), 0);
          this.colB.set(gradient(4294942720, 4278255360, 512), 512);
          this.inited = true;
        };
        SmokeyCircles2.prototype.draw = function(s) {
          var t = this.tmp, f2 = this.f;
          t.match(s);
          t.mode = 2;
          s.decay = 4;
          s.blur(t);
          var inv = 1 / this.period;
          var c1 = this.colA[ftol(inv * this.t * 1024) & 1023] | 0;
          var c2 = this.colB[ftol(inv * this.t * 1126.4) & 1023] | 0;
          t.circleWave(0.35, 0.5, 0.25, f2.wave0, c1);
          t.circleWave(0.35, 0.5, 0.255, f2.wave0, c1);
          t.circleWave(0.65, 0.5, 0.25, f2.wave1, c2);
          t.circleWave(0.65, 0.5, 0.255, f2.wave1, c2);
          t.zoom(s, 1.05);
        };
        return SmokeyCircles2;
      })(Effect2);
      SmokeyLines = (function(_super) {
        __extends5(SmokeyLines2, _super);
        function SmokeyLines2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.tmp = new Surf();
          return _this;
        }
        SmokeyLines2.prototype.init = function() {
          this.inited = true;
        };
        SmokeyLines2.prototype.draw = function(s) {
          var t = this.tmp, f2 = this.f;
          t.match(s);
          t.mode = 1;
          s.decay = 4;
          s.blur(t);
          t.lineWave(0.5, 0.25, 1, 0.5, f2.wave0, 4288675840 | 0);
          t.lineWave(0.5, 0.26, 1, 0.5, f2.wave0, 4288675840 | 0);
          t.lineWave(0.5, 0.75, 1, 0.5, f2.wave1, 4278190240 | 0);
          t.lineWave(0.5, 0.74, 1, 0.5, f2.wave1, 4278190240 | 0);
          t.zoom(s, 1.03);
        };
        return SmokeyLines2;
      })(Effect2);
      Vox = (function(_super) {
        __extends5(Vox2, _super);
        function Vox2() {
          return _super !== null && _super.apply(this, arguments) || this;
        }
        Vox2.prototype.init = function() {
          this.inited = true;
        };
        Vox2.prototype.draw = function(s) {
          var f2 = this.f;
          s.mode = 0;
          s.spectrum(0.5, 0.5, 1, 1, f2.freq0, f2.freq1, 4294942720 | 0, 4294967040 | 0, f2.ver);
          s.decay = 4;
          s.blur(s);
        };
        return Vox2;
      })(Effect2);
      Particles = (function(_super) {
        __extends5(Particles2, _super);
        function Particles2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.list = new PList();
          _this.cam = new Camera();
          _this.sprA = new Surf();
          _this.sprB = new Surf();
          _this.fire = new Uint32Array(128);
          _this.blue = new Uint32Array(128);
          _this.p = new Float64Array(P_SIZE);
          return _this;
        }
        Particles2.prototype.init = function() {
          this.list.reserve(this.cap);
          var t = new Surf(), n = this.f.W / 32 | 0;
          t.alloc(n, n);
          t.fill(4278190080 | 0);
          t.radial();
          var A2 = this.sprA, B = this.sprB;
          A2.match(t);
          B.match(t);
          A2.fill(4278190080 | 0);
          t.mode = 1;
          t.setLut(4294901760 | 0);
          t.blit(A2, 0, 0);
          t.setLut(4294967040 | 0);
          t.mode = 2;
          t.blit(A2, 0, 0);
          A2.mode = 1;
          B.fill(4278190080 | 0);
          B.radial();
          B.mode = 1;
          this.fire.set(gradient(4278190080, 4294967040, 64), 0);
          this.fire.set(gradient(4294967040, 4294901760, 64), 64);
          this.blue.set(gradient(4278190080, 4278190335, 128), 0);
          var c = this.cam;
          c.old = this.f.ver < 9;
          c.setViewport(1, 1);
          c.eye[0] = 0;
          c.eye[1] = this.eyeY;
          c.eye[2] = 1;
          c.off.fill(0);
          rotate(c.V, 0, 0.7, 0, 0, c.old);
          this.inited = true;
        };
        Particles2.prototype.run = function(s) {
          this.cam.old = this.f.ver < 9;
          _super.prototype.run.call(this, s);
        };
        Particles2.prototype.drawAll = function(s) {
          var L = this.list, a = L.a, c = this.cam, A2 = this.sprA, B = this.sprB;
          for (var i = L.count; i-- > 0; ) {
            var o = i * P_SIZE, life = a[o + LIFE];
            var k = life === 0 && this.f.ver >= 10 ? 127 : ftol((life - a[o + AGE]) / life * 127) & 255;
            var q = c.project(a[o + PX], a[o + PY], a[o + PZ]);
            A2.mode = 1;
            A2.setLut(this.fire[k] | 0);
            A2.blit(s, q[0], q[1]);
            q = c.project(a[o + PX], a[o + PY] * -1, a[o + PZ]);
            B.mode = 1;
            B.setLut(this.blue[k] | 0);
            B.blit(s, q[0], q[1]);
          }
        };
        return Particles2;
      })(Effect2);
      SC6 = new Float64Array(4);
      Flame = (function(_super) {
        __extends5(Flame2, _super);
        function Flame2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.cap = 200;
          _this.eyeY = -0.9;
          return _this;
        }
        Flame2.prototype.draw = function(s) {
          var f2 = this.f, p = this.p, L = this.list, a = L.a, i;
          for (i = 6; i > 0; i--) {
            p.fill(0);
            p[PX] = rnd();
            p[PY] = rnd();
            p[PZ] = rnd();
            normalize(p, PX, f2.ver < 9);
            scale3(p, PX, 0.2);
            scale3(p, PX, f2.rms * 0.015625);
            p[PY] = p[PY] - 0.5;
            p[VX] = rnd();
            p[VY] = rnd();
            p[VZ] = rnd();
            normalize(p, VX, f2.ver < 9);
            scale3(p, VX, 0.2);
            p[LIFE] = A.rand() * 9155552842799158e-20;
            L.add(p);
          }
          for (i = L.count; i-- > 0; ) {
            var o = i * P_SIZE, px = a[o + PX], pz = a[o + PZ];
            var r = Math.sqrt(pz * pz + px * px), ay;
            if (r === 0)
              ay = -0.4;
            else {
              ay = -(0.15 / r);
              if (!(ay > -0.4))
                ay = -0.4;
            }
            a[o + AY] = ay;
            var nx = px * -1, nz = pz * -1;
            var k = Math.sqrt(nz * nz + nx * nx) * 10;
            if (!(k < 2))
              k = 2;
            a[o + AX] = nx * k;
            a[o + AZ] = k * nz;
          }
          L.step(f2.dt);
          this.drawAll(s);
          s.decay = 4;
          s.blur(s);
        };
        return Flame2;
      })(Particles);
      Fountain = (function(_super) {
        __extends5(Fountain2, _super);
        function Fountain2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.cap = 1e3;
          _this.eyeY = -0.7;
          return _this;
        }
        Fountain2.prototype.draw = function(s) {
          var f2 = this.f, p = this.p, L = this.list, i;
          L.cull(16);
          var n = f2.rms * 0.2 < 0.1 ? 0 : 16;
          for (i = n; i > 0; i--) {
            p.fill(0);
            var base = i * 6.283185307179586 / 16;
            var ang = A.rand() * 3051850947599719e-20 * 6.283185307179586 / 16 + base;
            sincos87(ang, SC6);
            p[VX] = SC6[2] + SC6[3];
            p[VY] = -1;
            p[VZ] = SC6[0] + SC6[1];
            normalize(p, VX, f2.ver < 9);
            scale3(p, VX, 0.47);
            p[VY] = -0.3 - f2.rms * 0.14285714285714285;
            p[AY] = 6;
            p[LIFE] = 2;
            L.add(p);
          }
          L.step(f2.dt);
          for (i = L.count; i-- > 0; )
            L.bounce(i, 0);
          this.drawAll(s);
          s.decay = 12;
          s.blur(s);
        };
        return Fountain2;
      })(Particles);
      Spyro = (function(_super) {
        __extends5(Spyro2, _super);
        function Spyro2() {
          var _this = _super !== null && _super.apply(this, arguments) || this;
          _this.cap = 1e3;
          _this.eyeY = -0.9;
          _this.spin = 0.5;
          _this.turn = 0.1;
          _this.ang = 0;
          return _this;
        }
        Spyro2.prototype.draw = function(s) {
          var f2 = this.f, p = this.p, L = this.list;
          var n = 1 - ftol(f2.rms * -0.2) >>> 0;
          if (n >= 4)
            n = 4;
          var step = this.spin / 60 * 6.283185307179586;
          for (; n > 0; n--) {
            p.fill(0);
            sincos87(this.ang, SC6);
            p[VX] = SC6[2] + SC6[3];
            p[VY] = -1;
            p[VZ] = SC6[0] + SC6[1];
            normalize(p, VX, f2.ver < 9);
            scale3(p, VX, 0.47);
            p[VY] = -0.3 - f2.rms * 0.14285714285714285;
            p[AY] = 6;
            p[LIFE] = 4;
            L.add(p);
            p[VX] = p[VX] * -1;
            p[VZ] = p[VZ] * -1;
            L.add(p);
            this.ang = step + this.ang;
          }
          L.step(f2.dt);
          var rot = f2.dt * this.turn * 6.283185307179586;
          if (rot === 0)
            rot = 1 / 60 * this.turn * 6.283185307179586;
          rotate(this.cam.V, 0, 0, rot, 0, this.cam.old);
          for (var i = L.count; i-- > 0; )
            L.bounce(i, 0);
          this.drawAll(s);
          s.decay = 10;
          s.blur(s);
        };
        return Spyro2;
      })(Particles);
      Plenoptic = (function() {
        function Plenoptic2(cfg) {
          this.f = new Frame2();
          this.scr = new Surf();
          this.preset = 0;
          this.dll = 0;
          this.baseVer = 10;
          this.current = 0;
          this.countdown = 0;
          this.fade = 64;
          this.channels = 0;
          this.resolution = 0;
          this.lastTick = 0;
          this.frame = 0;
          this.out = { w: 0, h: 0, px: new Uint32Array(0) };
          this.black = false;
          this.needAlloc = true;
          cfg = cfg || {};
          this.options = Object.assign({}, cfg.options);
          var f2 = this.f;
          this.effects = [new SmokeyCircles(f2), new SmokeyLines(f2), new Vox(f2), new Flame(f2), new Fountain(f2), new Spyro(
          f2)];
          this.border = new Border(f2);
          this.channels = (cfg.channels || 0) | 0;
          f2.ver = this.baseVer = cfg.version === void 0 ? 10 : +cfg.version;
          this.resolution = cfg.resolution !== void 0 && cfg.resolution >= 0 && cfg.resolution < 6 ? cfg.resolution | 0 :
          0;
          this.tick = cfg.tick || (typeof performance !== "undefined" ? function() {
            return performance.now();
          } : function() {
            return Date.now();
          });
          this.lastTick = Math.floor(this.tick()) >>> 0;
          if (cfg.preset)
            this.setPreset(cfg.preset | 0);
        }
        Plenoptic2.prototype.seed = function(n) {
          A.srand(n | 0);
          return this;
        };
        Plenoptic2.prototype.resize = function(_w, _h) {
        };
        Plenoptic2.prototype.setPreset = function(n) {
          n = n | 0;
          if (n < 0 || n >= PRESETS4.length)
            return false;
          this.preset = n;
          this.dll = PRESETS4[n].dll;
          this.f.ver = PRESETS4[n].ver || this.baseVer;
          return true;
        };
        Plenoptic2.prototype.setResolution = function(n) {
          n = n | 0;
          if (n < 0 || n >= 6)
            return false;
          if (n !== this.resolution) {
            this.resolution = n;
            this.needAlloc = true;
            for (var _i = 0, _a = this.effects; _i < _a.length; _i++) {
              var e = _a[_i];
              e.inited = false;
              e.t = 0;
            }
            this.border.inited = false;
            this.border.t = 0;
          }
          return true;
        };
        Plenoptic2.prototype.render = function(L) {
          var f2 = this.f, s = this.scr;
          f2.freq0.set(L.freq[0]);
          f2.freq1.set(L.freq[1]);
          f2.wave0.set(L.wave[0]);
          f2.wave1.set(L.wave[1]);
          f2.state = L.state;
          if (this.channels === 1) {
            f2.freq1.set(f2.freq0);
            f2.wave1.set(f2.wave0);
          }
          var now = Math.floor(this.tick()) >>> 0;
          f2.dt = (now - this.lastTick >>> 0) * 1e-3;
          this.lastTick = now;
          if (f2.state !== 2)
            f2.dt = 0;
          f2.detect();
          if (this.needAlloc) {
            this.needAlloc = false;
            var r = RESOLUTIONS2[this.resolution];
            f2.W = r[0];
            f2.H = r[1];
            s.reset();
            s.alloc(r[0], r[1]);
            this.out = { w: r[0], h: r[1], px: new Uint32Array(r[0] * r[1]) };
          }
          this.black = false;
          if (f2.ver < 8 && f2.state === 1)
            this.dispatch();
          else if (f2.state >= 0) {
            if (f2.state < 2) {
              if (this.fade < 1)
                this.black = true;
              else {
                this.fade--;
                s.blur(s);
              }
            } else if (f2.state === 2) {
              this.fade = 64;
              this.dispatch();
            }
          }
          this.frame++;
          return this.present();
        };
        Plenoptic2.prototype.dispatch = function() {
          var s = this.scr;
          if (this.dll === 0) {
            if (!(0 < this.countdown)) {
              this.countdown = 120;
              this.current = A.rand() % 6;
            }
            this.countdown = this.countdown - this.f.dt;
          } else
            this.current = this.dll - 1;
          if (this.current < 6)
            this.effects[this.current].run(s);
          this.border.run(s);
        };
        Plenoptic2.prototype.present = function() {
          var o = this.out, w = o.w, h = o.h, d = o.px;
          if (this.black) {
            d.fill(0);
            return o;
          }
          var src = this.scr.px;
          for (var y = 0; y < h; y++) {
            var si = (h - 1 - y) * w, di = y * w;
            for (var x = 0; x < w; x++)
              d[di + x] = src[si + x] & 16777215;
          }
          return o;
        };
        Plenoptic2.prototype.debug = function() {
          return {
            engine: "Plenoptic",
            preset: this.preset,
            presetName: PRESET_NAMES5[this.preset],
            version: this.f.ver,
            effect: this.current,
            size: this.scr.w + "x" + this.scr.h,
            frame: this.frame,
            rms: this.f.rms,
            beat: this.f.beat,
            countdown: this.countdown,
            fade: this.fade
          };
        };
        Plenoptic2.PRESET_NAMES = PRESET_NAMES5;
        Plenoptic2.RESOLUTIONS = RESOLUTIONS2;
        return Plenoptic2;
      })();
      A.Plenoptic = Plenoptic;
    }
  });

  // upstream/visualizers/src/audio/wmp.ts
  var wmp_exports = {};
  __export(wmp_exports, {
    WmpAnalyzer: function() {
      return WmpAnalyzer;
    }
  });
  function toByte(p) {
    BITS4[0] = p;
    var b = UBITS[0], v = T1[b >>> 12 & 2047] + T22[b >>> 23 & 255];
    return v > 255 ? 255 : v < 0 ? 0 : v;
  }
  function fft(x, d, p, s, b2, c) {
    for (var i = 0; i < N; i++)
      d[REV[i]] = x[i];
    for (var i0 = 0, id = 4; i0 < N - 1; i0 = 2 * id - 2, id *= 4) {
      for (var i = i0; i < N; i += id) {
        var a = d[i], b = d[i + 1];
        d[i] = f(a + b);
        d[i + 1] = f(a - b);
      }
    }
    for (var n2 = 4, ts = N / 2; n2 <= N; n2 *= 2, ts /= 2) {
      var n4 = n2 >> 2, n8 = n2 >> 3;
      for (var i = 0, id = 2 * n2; i < N; i = 2 * id - n2, id *= 4) {
        for (var i1 = i; i1 < N; i1 += id) {
          var i2 = i1 + n4, i3 = i2 + n4, i4 = i3 + n4;
          var t1 = s(d[i3] + d[i4]);
          d[i4] = f(d[i4] - d[i3]);
          d[i3] = f(d[i1] - t1);
          d[i1] = f(t1 + d[i1]);
          if (n4 > 1) {
            var j0 = i1 + n8, j2 = i2 + n8, j3 = i3 + n8, j4 = i4 + n8;
            var a = s(p(d[j3] + d[j4]) * R22), b = b2(p(d[j3] - d[j4]) * R22);
            d[j4] = f(d[j2] - a);
            d[j3] = f(-d[j2] - a);
            d[j2] = f(d[j0] - b);
            d[j0] = f(b + d[j0]);
          }
        }
      }
      for (var j = 1; j < n8; j++) {
        var ss1 = S[j * ts], cc1 = S[j * ts + N / 2], ss3 = S[3 * j * ts], cc3 = S[3 * j * ts + N / 2];
        for (var i = 0, id = 2 * n2; i < N; i = 2 * id - n2, id *= 4) {
          for (var b = i; b < N; b += id) {
            var i1 = b + j, i2 = i1 + n4, i3 = i2 + n4, i4 = i3 + n4;
            var i5 = b + n4 - j, i6 = i5 + n4, i7 = i6 + n4, i8 = i7 + n4;
            var t1 = s(p(d[i7] * ss1) + p(d[i3] * cc1));
            var t2 = b2(p(d[i7] * cc1) - p(d[i3] * ss1));
            var t3 = s(p(d[i8] * ss3) + p(d[i4] * cc3));
            var t4 = f(p(d[i8] * cc3) - p(d[i4] * ss3));
            var t5 = f(t3 + t1), t6 = f(t4 + t2), u1 = c(t1 - t3), u2 = b2(t2 - t4);
            var a6 = d[i6];
            d[i3] = f(t6 - a6);
            d[i8] = f(a6 + t6);
            var a2 = d[i2];
            d[i7] = f(-a2 - u1);
            d[i4] = f(a2 - u1);
            var a1 = d[i1];
            d[i6] = f(a1 - t5);
            d[i1] = f(a1 + t5);
            var a5 = d[i5];
            d[i5] = f(a5 - u2);
            d[i2] = f(a5 + u2);
          }
        }
      }
    }
  }
  var N, HALF, f, W4, S, REV, T1, T22, BITS4, UBITS, R22, same, ROUNDING, P2, Q2, STEP, TOL, WmpAnalyzer;
  var init_wmp = __esm({
    "upstream/visualizers/src/audio/wmp.ts": function() {
      N = 2048;
      HALF = 1024;
      f = Math.fround;
      W4 = new Float32Array(N);
      S = new Float32Array(2 * N);
      REV = new Uint16Array(N);
      T1 = new Int32Array(2048);
      T22 = new Int32Array(256);
      (function() {
        var step = 6.28318530717958 / (N - 1), step2 = step + step, step3 = step * 3;
        for (var n = 0; n < N; n++) {
          W4[n] = 0.35875 - Math.cos(n * step) * 0.48829 + Math.cos(n * step2) * 0.14128 - Math.cos(n * step3) * 0.01168;
        }
        var a = 3.14159265358979 / N;
        for (var k = 1; k < N / 2; k++) {
          var s = f(Math.sin(a * k));
          S[k] = S[N - k] = s;
          S[N + k] = S[2 * N - k] = -s;
        }
        S[N / 2] = 1;
        S[3 * N / 2] = -1;
        for (var i = 0; i < N; i++) {
          var r = 0;
          for (var b = 0, x = i; b < 11; b++, x >>= 1)
            r = r << 1 | x & 1;
          REV[i] = r;
        }
        var K2 = 255 / 80 * 10 * Math.log10(2);
        for (var m = 0; m < 2048; m++)
          T1[m] = Math.trunc(K2 * Math.log2(1 + m / 2048) + 0.5);
        for (var e = 0; e < 256; e++)
          T22[e] = Math.trunc(K2 * (e - 127) + 0.5);
      })();
      BITS4 = new Float32Array(1);
      UBITS = new Uint32Array(BITS4.buffer);
      R22 = f(Math.SQRT1_2);
      same = function(v) {
        return v;
      };
      ROUNDING = {
        wmp12: [f, f, f, f],
        wmp11: [same, f, f, f],
        wmp9: [same, same, same, f],
        wmp7: [same, same, f, same]
      };
      P2 = new Float32Array(N);
      Q2 = new Float32Array(HALF);
      STEP = 21.533203125;
      TOL = f(1e-3);
      WmpAnalyzer = (function() {
        function WmpAnalyzer2(rate, channels, build) {
          if (build === void 0) {
            build = "wmp12";
          }
          this.rate = rate;
          this.channels = channels;
          this.build = build;
          this.freq = [new Uint8Array(HALF), new Uint8Array(HALF)];
          this.wave = [new Uint8Array(HALF).fill(128), new Uint8Array(HALF).fill(128)];
          this.fixed = [new Uint8Array(HALF), new Uint8Array(HALF)];
          this.ts = 0;
          this.count = 0;
          this.onSnapshot = null;
          this.hist = [new Float32Array(N), new Float32Array(N)];
          this.wb = [new Uint8Array(N), new Uint8Array(N)];
          this.fill = 0;
          this.skip = 0;
          this.clock = 0;
          this.have = 0;
          this.fed = 0;
          this.r = ROUNDING[build];
          this.hop = Math.floor(rate / 30);
          var bw = this.bw = f(rate * 48828125e-11);
          var e = 1;
          for (var x = 0; !(x >= 20); ) {
            e++;
            x = f(x + bw);
            if (e >= HALF)
              break;
          }
          this.e = e;
          this.pending = new Int16Array(this.hop * channels);
        }
        WmpAnalyzer2.prototype.process = function(pcm, frames, ts) {
          var sr = this.rate, hop = this.hop, before = this.count;
          this.clock = ts - Math.floor(this.fill * 1e7 / sr);
          var p = 0, anchor = 0;
          if (this.skip > 0) {
            p = this.skip;
            this.clock += Math.floor(this.skip * 1e7 / sr);
            this.skip = 0;
          }
          var ok = this.read(pcm, p, frames);
          while (ok) {
            this.fill = 0;
            this.snapshot();
            anchor += hop;
            this.clock += Math.floor(hop * 1e7 / sr);
            if (anchor > frames) {
              this.skip = N - hop;
              break;
            }
            if (hop < N) {
              for (var c = 0; c < this.channels; c++) {
                this.hist[c].copyWithin(0, hop);
                this.wb[c].copyWithin(0, hop);
              }
              this.fill = N - hop;
            }
            ok = this.read(pcm, anchor, frames);
          }
          return this.count - before;
        };
        WmpAnalyzer2.prototype.push = function(pcm, frames) {
          if (frames === void 0) {
            frames = pcm.length / this.channels;
          }
          var ch = this.channels, hop = this.hop, buf = this.pending;
          var made = 0;
          for (var i = 0; i < frames; ) {
            var take = Math.min(hop - this.have, frames - i);
            buf.set(pcm.subarray(i * ch, (i + take) * ch), this.have * ch);
            this.have += take;
            i += take;
            if (this.have === hop) {
              made += this.process(buf, hop, Math.floor(this.fed * 1e7 / this.rate));
              this.fed += hop;
              this.have = 0;
            }
          }
          return made;
        };
        WmpAnalyzer2.prototype.reset = function() {
          this.fill = this.skip = this.have = 0;
          for (var c = 0; c < 2; c++) {
            this.freq[c].fill(0);
            this.fixed[c].fill(0);
            this.wave[c].fill(128);
          }
        };
        WmpAnalyzer2.prototype.read = function(pcm, p, end) {
          var ch = this.channels;
          while (this.fill < N) {
            if (p >= end)
              return false;
            for (var c = 0; c < ch; c++) {
              var s = pcm[p * ch + c];
              this.hist[c][this.fill] = s;
              this.wb[c][this.fill] = (s >> 8) + 128;
            }
            p++;
            this.fill++;
          }
          return true;
        };
        WmpAnalyzer2.prototype.snapshot = function() {
          var _a;
          var e = this.e, last = HALF - 1 - e;
          for (var c = 0; c < this.channels; c++) {
            var h = this.hist[c], out = this.freq[c];
            for (var n = 0; n < N; n++)
              h[n] = f(W4[n] * h[n]);
            var _b = this.r, p = _b[0], s = _b[1], b = _b[2], cc = _b[3];
            fft(h, P2, p, s, b, cc);
            for (var j = 1; j < HALF; j++) {
              var re = P2[j], im = P2[N - j];
              P2[j] = f(p(p(im * im) + p(re * re)) * 2384185791015625e-22);
            }
            for (var i = 0; i < HALF; i++)
              out[i] = i < last ? toByte(P2[e + 1 + i]) : 0;
            this.fixedStep(this.fixed[c]);
            this.wave[c].set(this.wb[c].subarray(0, HALF));
          }
          if (this.channels === 1) {
            this.freq[1].set(this.freq[0]);
            this.fixed[1].set(this.fixed[0]);
            this.wave[1].set(this.wave[0]);
          }
          this.ts = this.clock;
          this.count++;
          (_a = this.onSnapshot) === null || _a === void 0 ? void 0 : _a.call(this);
        };
        WmpAnalyzer2.prototype.fixedStep = function(out) {
          var e = this.e, bw = this.bw, d = STEP - bw;
          if (d >= -TOL && d <= TOL) {
            for (var i = 0; i < HALF; i++)
              Q2[i] = i < HALF - e ? P2[e + i] : 0;
          } else {
            var p = this.r[0], ratio = f(STEP / bw);
            Q2.fill(0);
            var frac = 1;
            for (var i = 0, j = e; i < HALF && j < HALF; i++) {
              var acc = 0, rem = ratio;
              while (rem > 0) {
                var take = rem <= frac ? rem : frac;
                if (take > 1)
                  take = 1;
                acc = p(acc + p(take * P2[j]));
                rem = p(rem - take);
                frac = p(frac - take);
                if (frac <= 0) {
                  frac = 1;
                  j++;
                }
              }
              frac = f(frac);
              Q2[i] = acc;
            }
          }
          for (var i = 0; i < HALF; i++) {
            var q = Q2[i];
            out[i] = toByte(q > 0 ? q : 1);
          }
        };
        return WmpAnalyzer2;
      })();
    }
  });

  // <stdin>
  var require_stdin = __commonJS({
    "<stdin>": function(exports) {
      var JSBI = require_jsbi_umd();
      var root = typeof window === "undefined" ? global : window;
      var native = typeof root.BigInt === "function";
      var ops = native ? {
        BigInt: root.BigInt,
        toNumber: Number,
        add: function(a, b) {
          return a + b;
        },
        subtract: function(a, b) {
          return a - b;
        },
        multiply: function(a, b) {
          return a * b;
        },
        divide: function(a, b) {
          return a / b;
        },
        remainder: function(a, b) {
          return a % b;
        },
        exponentiate: function(a, b) {
          var zero2 = root.BigInt(0), one = root.BigInt(1), two = root.BigInt(2);
          var result = one;
          while (b > zero2) {
            if (b % two === one) result *= a;
            b /= two;
            if (b > zero2) a *= a;
          }
          return result;
        },
        bitwiseAnd: function(a, b) {
          return a & b;
        },
        bitwiseOr: function(a, b) {
          return a | b;
        },
        bitwiseXor: function(a, b) {
          return a ^ b;
        },
        leftShift: function(a, b) {
          return a << b;
        },
        signedRightShift: function(a, b) {
          return a >> b;
        },
        lessThan: function(a, b) {
          return a < b;
        },
        lessThanOrEqual: function(a, b) {
          return a <= b;
        },
        greaterThan: function(a, b) {
          return a > b;
        },
        greaterThanOrEqual: function(a, b) {
          return a >= b;
        },
        equal: function(a, b) {
          return a === b;
        },
        notEqual: function(a, b) {
          return a !== b;
        },
        unaryMinus: function(a) {
          return -a;
        },
        bitwiseNot: function(a) {
          return ~a;
        }
      } : JSBI;
      var zero = ops.BigInt(0);
      ops.truthy = function(value) {
        return !ops.equal(value, zero);
      };
      root.Wmp8BigInt = ops;
      if (!DataView.prototype.getBigUint64 || !DataView.prototype.setBigUint64) {
        shift = ops.BigInt(32), lowMask = ops.BigInt("4294967295");
        DataView.prototype.getBigUint64 = function(index, little) {
          var high = this.getUint32(little ? index + 4 : index, little);
          var low = this.getUint32(little ? index : index + 4, little);
          return ops.bitwiseOr(ops.leftShift(ops.BigInt(high), shift), ops.BigInt(low));
        };
        DataView.prototype.setBigUint64 = function(index, value, little) {
          var high = ops.toNumber(ops.bitwiseAnd(ops.signedRightShift(value, shift), lowMask));
          var low = ops.toNumber(ops.bitwiseAnd(value, lowMask));
          this.setUint32(little ? index + 4 : index, high, little);
          this.setUint32(little ? index : index + 4, low, little);
        };
      }
      var shift;
      var lowMask;
      exports.A = (init_ns(), __toCommonJS(ns_exports)).A;
      exports.Bars = (init_bars(), __toCommonJS(bars_exports)).Bars;
      exports.Spikes = (init_spikes(), __toCommonJS(spikes_exports)).Spikes;
      exports.Ambience = (init_ambience(), __toCommonJS(ambience_exports)).Ambience;
      exports.Battery = (init_battery(), __toCommonJS(battery_exports)).Battery;
      exports.Plenoptic = (init_plenoptic(), __toCommonJS(plenoptic_exports)).Plenoptic;
      exports.WmpAnalyzer = (init_wmp(), __toCommonJS(wmp_exports)).WmpAnalyzer;
    }
  });
  return require_stdin();
})();
