# Vite + Scittle + Josh REPL 集成方案

## 目标

创建一个 ClojureScript 开发环境，该环境结合了 Vite 的高速文件服务和现代前端工具链，以及 `cljs-josh` 提供的、由 `sci` 驱动的、内置于浏览器的强大 REPL。

此方案的核心是：
*   **Vite**: 负责提供静态文件（HTML, CSS, JS）和作为开发服务器。
*   **Scittle**: 在浏览器中解释执行 ClojureScript 代码。
*   **cljs-josh**: 提供 nREPL 服务器和 WebSocket 服务器，实现编辑器与浏览器之间的 REPL 通信。

为了简化架构和集成复杂度，本方案**放弃了自动文件重载**功能。开发者需要手动刷新浏览器来查看对 `.cljs` 文件的更改。

## 架构概览

1.  **开发者**: 在编辑器中编写 ClojureScript 代码，并通过 nREPL 客户端连接到 nREPL 服务器。
2.  **Vite 开发服务器** (e.g., `localhost:3000`): 提供项目的 `index.html`、CSS 以及 `scittle` 相关的 JavaScript 文件。
3.  **`start-repl.js` 脚本**: 一个独立的 Node.js 脚本，负责启动 `josh` 的核心服务。
4.  **Josh nREPL 服务器** (e.g., `localhost:7888`): 接收来自编辑器的代码评估请求。
5.  **Josh WebSocket 服务器** (e.g., `localhost:9999`): 在 nREPL 服务器和浏览器之间双向转发代码和结果。
6.  **浏览器**: 加载由 Vite 提供的页面。`scittle.js` 解释执行 `<script type="application/x-scittle">` 标签中的 ClojureScript 代码。`scittle.nrepl.js` 通过 WebSocket 与 `josh` 通信，实现 REPL 评估。

## 实施步骤

### 1. 项目初始化与依赖安装

1.  使用 Vite 初始化一个新的项目：
    ```bash
    npm create vite@latest . -- --template vanilla
    ```
2.  安装 `cljs-josh`，它会自动引入 `scittle` 等必要依赖：
    ```bash
    npm install cljs-josh
    ```
3.  清理 Vite 项目，保留 `index.html`，并创建你的 ClojureScript 源码目录，例如 `src/main.cljs`。

### 2. 准备 Scittle 和 Josh 脚本

Vite 需要能够为 `scittle.js` 和 `scittle.nrepl.js` 提供服务。

1.  在项目根目录下创建 `public/scittle` 文件夹。
2.  从 `node_modules` 中复制以下文件：
    *   `node_modules/scittle/dist/scittle.js` -> `public/scittle/scittle.js`
    *   `node_modules/cljs-josh/scittle.nrepl.js` -> `public/scittle/scittle.nrepl.js` (如果此路径不正确，请查阅 `cljs-josh` 的文档或源码以找到正确的文件)

### 3. 配置 Vite (`vite.config.js`)

Vite 的配置非常简单，因为它不需要处理任何 ClojureScript 编译。

```javascript
// vite.config.js
import { defineConfig } from 'vite';

export default defineConfig({
  server: {
    port: 3000, // Vite 开发服务器端口
  },
  // Vite 默认会提供 public 目录下的文件
});
```

### 4. 修改 `index.html`

修改 `index.html` 以加载 `scittle` 和你的 ClojureScript 应用代码。

```html
<!-- index.html -->
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Vite + Scittle REPL</title>
  <!-- 你的 CSS 文件 -->
  <link rel="stylesheet" href="/style.css" />
</head>
<body>
  <div id="app"></div>

  <!-- 1. 加载 Scittle 核心 -->
  <script src="/scittle/scittle.js"></script>

  <!-- 2. 设置 nREPL WebSocket 端口并加载客户端 -->
  <!-- 这个端口需要与 start-repl.js 脚本中的配置一致 -->
  <script>
    var SCITTLE_NREPL_WEBSOCKET_PORT = 9999;
  </script>
  <script src="/scittle/scittle.nrepl.js"></script>

  <!-- 3. 加载你的 ClojureScript 应用代码 -->
  <!-- Scittle 会自动解释执行 type="application/x-scittle" 的脚本 -->
  <script type="application/x-scittle" src="/src/main.cljs"></script>

</body>
</html>
```

### 5. 创建 `start-repl.js` 脚本

这是集成的关键。在项目根目录下创建 `scripts/start-repl.js`。这个脚本负责启动 `josh` 的 nREPL 和 WebSocket 服务器。

**注意**: 以下是一个概念性的实现。`cljs-josh` 可能需要被修改以支持这种模块化的调用方式，或者你可能需要使用 `nbb` (Nbb) 的 API 来加载和执行 `josh.cljs` 中的特定函数。

```javascript
// scripts/start-repl.js
// 这是一个概念性的脚本，实际的实现可能需要根据 cljs-josh 的内部结构进行调整。

import { addClassPath, loadFile } from 'nbb'; // josh 依赖 nbb
import { fileURLToPath } from 'node:url';
import { dirname, resolve } from 'node:path';
import { cwd } from 'node:process';

const __dirname = fileURLToPath(dirname(import.meta.url));

// 将 josh 添加到 nbb 的类路径中
addClassPath(resolve(__dirname, '../node_modules/cljs-josh'));

// 加载 josh.cljs 模块
// 这里的挑战是如何从 josh.cljs 中导出并调用 start-nrepl-server! 和 start-ws-server!
// 可能需要修改 josh.cljs 以便它可以被作为一个模块导入，或者使用 nbb 的 eval 功能。

// --- 概念性调用 ---
// 假设我们可以以某种方式获取这些函数
// const joshModule = await loadFile(resolve(__dirname, '../node_modules/cljs-josh/josh.cljs'));
// const { start-nrepl-server!, start-ws-server! } = joshModule;

const nreplPort = 7888;
const wsPort = 9999;
const nreplHost = "127.0.0.1";

console.log(`Attempting to start Josh nREPL server on ${nreplHost}:${nreplPort}`);
console.log(`Attempting to start Josh WebSocket server on port ${wsPort}`);

// --- 调用启动函数 ---
// await start-nrepl-server!(nreplPort, nreplHost);
// await start-ws-server!(wsPort);

// --- 写入 .nrepl-port 文件 ---
// import { writeFile } from 'fs/promises';
// await writeFile(resolve(cwd(), '.nrepl-port'), String(nreplPort));

console.log("\n--- Josh REPL Services Started ---");
console.log(`nREPL server: nrepl://${nreplHost}:${nreplPort}`);
console.log(`WebSocket server: ws://localhost:${wsPort}`);
console.log("Please connect your editor to the nREPL server.");
console.log("Ensure your index.html has the correct SCITTLE_NREPL_WEBSOCKET_PORT.");
console.log("-----------------------------------\n");

// 保持脚本运行
// process.stdin.resume();
```

### 6. 更新 `package.json` 脚本

在 `package.json` 中添加方便的脚本。

```json
"scripts": {
  "dev": "vite",
  "repl": "node scripts/start-repl.js",
  "build": "vite build",
  "preview": "vite preview"
}
```

## 开发工作流程

1.  **启动 Vite 开发服务器**:
    ```bash
    npm run dev
    ```
    这将在 `localhost:3000` 上启动你的应用。

2.  **启动 Josh REPL 服务**:
    ```bash
    npm run repl
    ```
    这将在后台启动 nREPL 服务器 (`localhost:7888`) 和 WebSocket 服务器 (`localhost:9999`)。

3.  **连接编辑器**: 将你的编辑器（如 VS Code + Calva）连接到 `nrepl://localhost:7888`。

4.  **在浏览器中打开应用**: 访问 `http://localhost:3000`。

5.  **开始开发**:
    *   **通过 REPL 交互**: 在编辑器的 REPL 中评估的任何 ClojureScript 代码都会通过 WebSocket 发送到浏览器，由 `sci` 实时执行，结果会返回给编辑器。
    *   **修改源文件**: 当你修改并保存 `.cljs` 文件后，**你需要手动刷新浏览器 (F5)** 来加载最新的代码。之后，你就可以通过 REPL 与这个更新后的应用进行交互了。

## 优势与权衡

### 优势

*   **极快的 REPL 交互**: 代码由 `sci` 在浏览器中直接解释执行，几乎没有延迟。
*   **解耦的架构**: Vite 和 `josh` 各司其职，互不干扰。
*   **利用现代工具链**: 可以享受 Vite 生态系统带来的便利（尽管对于纯 `.cljs` 开发，用途有限）。
*   **相对简单的设置**: 通过放弃自动重载，集成的复杂性大大降低。

### 权衡

*   **无自动文件重载**: 这是主要的权衡。任何对源文件的更改都需要手动刷新浏览器才能生效。这对于习惯了传统 HMR 的开发者来说可能是一个习惯的改变。
*   **`start-repl.js` 的实现**: 该脚本的成功实现依赖于 `cljs-josh` 的模块化程度或 `nbb` API 的深入使用，这可能需要一些探索和 experimentation。
*   **库的兼容性**: `scittle`/`sci` 主要支持纯 ClojureScript 的核心库和一些专门为其适配的库。对于复杂的、依赖 Java 互操作或特定编译器宏的库，可能无法在此环境中运行。
