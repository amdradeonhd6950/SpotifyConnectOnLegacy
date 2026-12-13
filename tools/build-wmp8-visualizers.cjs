// Rebuild app/src/main/assets/wmp8/engine.js from the MIT upstream revision.
// With npm dependencies typescript@5.9.3, esbuild@0.25.12 and jsbi@4.3.2 in the
// working directory, run: node tools/build-wmp8-visualizers.cjs UPSTREAM OUTPUT
// UPSTREAM is ryancircelli/wmp-legacy-visualizers at the revision below. The
// generated bundle is checked in so Android builds can run without Node.
const path = require("node:path");
const { createRequire } = require("node:module");

const revision = "cc79d5f28640d6c00926e9a90c039f645f59b03f";
const [upstream, output] = process.argv.slice(2);
if (!upstream || !output) throw new Error("Pass an upstream checkout and an output path.");
const load = createRequire(path.join(process.cwd(), "package.json"));
const ts = load("typescript");
const esbuild = load("esbuild");
const jsbi = path.join(path.dirname(load.resolve("jsbi")), "jsbi-umd.js");
const source = path.resolve(upstream, "visualizers/src");

const modules = {
    ns: "ns", Bars: "bars", Spikes: "spikes/index", Ambience: "ambience/index",
    Battery: "battery/index", Plenoptic: "plenoptic/index", WmpAnalyzer: "audio/wmp"
};
const options = {
    module: ts.ModuleKind.CommonJS,
    moduleResolution: ts.ModuleResolutionKind.Node10,
    target: ts.ScriptTarget.ES2020,
    skipLibCheck: true
};
const filenames = Object.values(modules).map(name => path.join(source, name + ".ts"));
const program = ts.createProgram(filenames, options);
const types = program.getTypeChecker();
const k = ts.SyntaxKind;
const infix = new Map([
    [k.PlusToken, "add"], [k.MinusToken, "subtract"], [k.AsteriskToken, "multiply"],
    [k.SlashToken, "divide"], [k.PercentToken, "remainder"], [k.AsteriskAsteriskToken, "exponentiate"],
    [k.AmpersandToken, "bitwiseAnd"], [k.BarToken, "bitwiseOr"], [k.CaretToken, "bitwiseXor"],
    [k.LessThanLessThanToken, "leftShift"], [k.GreaterThanGreaterThanToken, "signedRightShift"],
    [k.LessThanToken, "lessThan"], [k.LessThanEqualsToken, "lessThanOrEqual"],
    [k.GreaterThanToken, "greaterThan"], [k.GreaterThanEqualsToken, "greaterThanOrEqual"],
    [k.EqualsEqualsEqualsToken, "equal"], [k.ExclamationEqualsEqualsToken, "notEqual"],
    [k.EqualsEqualsToken, "equal"], [k.ExclamationEqualsToken, "notEqual"]
]);
const compound = new Map([
    [k.PlusEqualsToken, "add"], [k.MinusEqualsToken, "subtract"],
    [k.AsteriskEqualsToken, "multiply"], [k.SlashEqualsToken, "divide"],
    [k.AmpersandEqualsToken, "bitwiseAnd"], [k.BarEqualsToken, "bitwiseOr"],
    [k.CaretEqualsToken, "bitwiseXor"], [k.LessThanLessThanEqualsToken, "leftShift"],
    [k.GreaterThanGreaterThanEqualsToken, "signedRightShift"]
]);

// Older WebViews cannot even parse a BigInt literal. Lower only bigint
// expressions, preserving native number operators throughout the renderer.
function lowerBigInt(context) {
    const f = context.factory;
    const isBig = node => !!(types.getTypeAtLocation(node).flags & ts.TypeFlags.BigIntLike);
    const op = (name, args) => f.createCallExpression(
        f.createPropertyAccessExpression(f.createIdentifier("Wmp8BigInt"), name), undefined, args);
    const literal = value => op("BigInt", [f.createStringLiteral(value)]);
    const visit = node => {
        if (ts.isBigIntLiteral(node)) return literal(node.text.slice(0, -1));
        if (ts.isCallExpression(node) && ts.isIdentifier(node.expression)) {
            if (node.expression.text === "BigInt") return op("BigInt", node.arguments.map(visit));
            if (node.expression.text === "Number" && node.arguments.length === 1 && isBig(node.arguments[0])) {
                return op("toNumber", [visit(node.arguments[0])]);
            }
        }
        if (ts.isBinaryExpression(node)) {
            const kind = node.operatorToken.kind;
            const leftBig = isBig(node.left);
            const rightBig = isBig(node.right);
            if (kind === k.AmpersandAmpersandToken || kind === k.BarBarToken) {
                return f.updateBinaryExpression(node, condition(node.left), node.operatorToken, condition(node.right));
            }
            if (leftBig && rightBig && infix.has(kind)) return op(infix.get(kind), [visit(node.left), visit(node.right)]);
            if (leftBig && rightBig && compound.has(kind)) {
                if (!ts.isIdentifier(node.left)) throw new Error("Unhandled BigInt compound target.");
                return f.createAssignment(visit(node.left), op(compound.get(kind), [visit(node.left), visit(node.right)]));
            }
        }
        if ((ts.isPrefixUnaryExpression(node) || ts.isPostfixUnaryExpression(node)) && isBig(node.operand)) {
            const value = visit(node.operand);
            if (node.operator === k.MinusToken) return op("unaryMinus", [value]);
            if (node.operator === k.TildeToken) return op("bitwiseNot", [value]);
            if (node.operator === k.ExclamationToken) return f.createPrefixUnaryExpression(k.ExclamationToken, op("truthy", [value]));
            if (node.operator === k.PlusPlusToken || node.operator === k.MinusMinusToken) {
                if (!ts.isExpressionStatement(node.parent)
                        && !(ts.isForStatement(node.parent) && node.parent.incrementor === node)) {
                    throw new Error("Unhandled BigInt increment result.");
                }
                return f.createAssignment(value, op(node.operator === k.PlusPlusToken ? "add" : "subtract",
                    [value, literal("1")]));
            }
        }
        if (ts.isIfStatement(node)) return f.updateIfStatement(
            node, condition(node.expression), visit(node.thenStatement), node.elseStatement && visit(node.elseStatement));
        if (ts.isConditionalExpression(node)) return f.updateConditionalExpression(
            node, condition(node.condition), node.questionToken, visit(node.whenTrue), node.colonToken, visit(node.whenFalse));
        return ts.visitEachChild(node, visit, context);
    };
    const condition = node => isBig(node) ? op("truthy", [visit(node)]) : visit(node);
    return visit;
}

const nodeSource = `var JSBI = require(${JSON.stringify(jsbi)});
var root = typeof window === "undefined" ? global : window;
var native = typeof root.BigInt === "function";
var ops = native ? {
    BigInt: root.BigInt,
    toNumber: Number,
    add: function(a,b) { return a + b; },
    subtract: function(a,b) { return a - b; },
    multiply: function(a,b) { return a * b; },
    divide: function(a,b) { return a / b; },
    remainder: function(a,b) { return a % b; },
    exponentiate: function(a,b) {
        var zero = root.BigInt(0), one = root.BigInt(1), two = root.BigInt(2);
        var result = one;
        while (b > zero) {
            if (b % two === one) result *= a;
            b /= two;
            if (b > zero) a *= a;
        }
        return result;
    },
    bitwiseAnd: function(a,b) { return a & b; },
    bitwiseOr: function(a,b) { return a | b; },
    bitwiseXor: function(a,b) { return a ^ b; },
    leftShift: function(a,b) { return a << b; },
    signedRightShift: function(a,b) { return a >> b; },
    lessThan: function(a,b) { return a < b; },
    lessThanOrEqual: function(a,b) { return a <= b; },
    greaterThan: function(a,b) { return a > b; },
    greaterThanOrEqual: function(a,b) { return a >= b; },
    equal: function(a,b) { return a === b; },
    notEqual: function(a,b) { return a !== b; },
    unaryMinus: function(a) { return -a; },
    bitwiseNot: function(a) { return ~a; }
} : JSBI;
var zero = ops.BigInt(0);
ops.truthy = function(value) { return !ops.equal(value, zero); };
root.Wmp8BigInt = ops;
if (!DataView.prototype.getBigUint64 || !DataView.prototype.setBigUint64) {
    var shift = ops.BigInt(32), lowMask = ops.BigInt("4294967295");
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
${Object.entries(modules).map(([name, file]) => {
    const member = name === "ns" ? "A" : name;
    return "exports." + member + " = require(" + JSON.stringify("./" + file + ".ts") + ")." + member + ";";
}).join("\n")}
`;

esbuild.build({
    stdin: { contents: nodeSource, resolveDir: source },
    outfile: path.resolve(output), bundle: true, format: "iife", globalName: "Wmp8Engine",
    target: "es5", legalComments: "inline", lineLimit: 120,
    banner: { js: "// Generated from wmp-legacy-visualizers " + revision + " (MIT) and JSBI (Apache-2.0).\n"
        + "// See tools/build-wmp8-visualizers.cjs and packaged license notices." },
    plugins: [{
        name: "wmp8-es5",
        setup(build) {
            build.onLoad({ filter: /\.ts$/ }, args => {
                const filename = args.path.replaceAll("\\", "/");
                const file = program.getSourceFile(filename) || program.getSourceFile(args.path);
                if (!file) throw new Error("Missing TypeScript source from program: " + filename);
                const result = ts.transform(file, [lowerBigInt]);
                const text = ts.createPrinter().printFile(result.transformed[0]);
                result.dispose();
                const compiled = ts.transpileModule(text, {
                    fileName: args.path,
                    compilerOptions: { ...options, target: ts.ScriptTarget.ES5,
                        module: ts.ModuleKind.ESNext, removeComments: true }
                }).outputText;
                return { contents: compiled, loader: "js" };
            });
        }
    }]
}).catch(error => {
    console.error(error);
    process.exitCode = 1;
});
