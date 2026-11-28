module.exports = {
  testEnvironment: "jsdom",
  setupFiles: ["<rootDir>/jest.setup.cjs"],
  setupFilesAfterEnv: ["<rootDir>/src/setupTests.ts"],
  transform: {
    "^.+\\.(ts|tsx|js|jsx)$": ["babel-jest", {
      presets: [
        ["@babel/preset-env", { targets: { node: "current" }, modules: "commonjs" }],
        ["@babel/preset-react", { runtime: "automatic" }],
        "@babel/preset-typescript"
      ],
      plugins: [require.resolve("./babel-import-meta.cjs")]
    }]
  },
  transformIgnorePatterns: [
    "node_modules/(?!(lucide-react)/)"
  ],
  moduleNameMapper: {
    "\\.(css|less|scss|sass)$": "identity-obj-proxy"
  },
  collectCoverageFrom: [
    "src/types.ts",
    "src/api.ts"
  ]
};