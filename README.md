将vite与josh结合的方法总结如下：
运行npx josh时，会启动三个服务器：
- Express HTTP 服务器
: 为你的静态文件（如 index.html, main.cljs, CSS）提供服务。它默认在端口 8000 上运行。
- nREPL 服务器
: 一个基于 TCP 的 nREPL 服务器，用于你的编辑器连接。它从 .nrepl.edn 读取端口配置（例如，你项目中的 7888）。
- WebSocket 服务器
: 一个独立的 WebSocket 服务器，浏览器中的 REPL 客户端会连接到这个服务器。它的端口是动态分配的，或者也可以在 .nrepl.edn 中配置。
josh 使用 node-watch 来监视项目目录中 .cljs 和 .css 文件的变化。当检测到变化时，它会通过 SSE 连接向浏览器发送一个重载信号，浏览器中的 loader 脚本会重新加载被修改的 Scittle 标签或 CSS 链接。

Express HTTP服务器会在用户访问index.html时，在里面动态插入对scittle.nrepl.js的引用，scittle.nrepl.js会自动与WebSocket 服务器建立连接（端口随机）

如果使用vite，就缺少了这个动态插入的过程，需要人工在index.html中补上这段
<script>
    var SCITTLE_NREPL_WEBSOCKET_PORT = 9999;
  </script>
  <script src="https://cdn.jsdelivr.net/npm/scittle@0.7.28/dist/scittle.nrepl.js"></script>

这里指定端口为9999，需要在项目根目录下建立.nrepl.edn文件，其中规定
{:port 7888
 :ws-port 9999}
 
这样，scittle.nrepl.js会自动与WebSocket 服务器通过9999端口进行连接。
calva与nREPL 服务器通过7888端口进行连接。

项目启动时，可以分两个终端，一个执行npx josh，另一个执行npm run dev启动vite。这样同时启动了web服务器8000和web服务器3000，端口不冲突，实际也没啥问题。
如果调试时，需要启动josh，如果正式运行时，不启动josh就可以。
SCI中的clojure script是解释方式执行的，不需要在任何地方配置编译插件。


# Josh ClojureScript Project

A simple ClojureScript project using Reagent for building user interfaces.

## Project Structure

- `main.cljs` - Main application file containing the Reagent component
- `index.html` - HTML entry point
- `style.css` - CSS styles
- `LLM_CODE_STYLE.md` - Clojure code style guidelines

## Dependencies

- `cljs-josh` ^0.2.3 - ClojureScript build tool and development environment
- `reagent.core` - Reagent library for React-like components
- `reagent.dom` - DOM rendering for Reagent

## Development

This project includes nREPL support for interactive development.

### Running the Application

The application renders a simple counter component with:
- A "Hello" heading
- State display showing the current counter value
- An increment button

### REPL Development

The project is configured with nREPL for interactive development. You can connect to the REPL and evaluate Clojure expressions live.

## Code Style

This project follows the Clojure style guidelines outlined in `LLM_CODE_STYLE.md`, including:
- Using `if` for single condition checks
- Minimizing unnecessary `let` bindings
- Using destructuring in function parameters
- Following Clojure naming conventions
- Prefering `clojure.string` functions over Java interop
