# Vite + Scittle + Josh REPL 集成 - 问题排查与解决

## 问题描述

在将 `cljs-josh` 的 nREPL 集成到基于 Vite 的 ClojureScript 项目中时，浏览器端报告 WebSocket 连接错误：`WebSocket connection to 'ws://localhost:9999/' failed: Error in connection establishment: net::ERR_CONNECTION_REFUSED`。

## 排查过程

### 1. 初始配置验证

*   **目标**: 验证 Vite 和 `josh` 的基本服务是否按预期启动。
*   **操作**: 运行 `npm run dev` (Vite) 和 `npm run repl` (`josh`)。
*   **观察**: Vite 服务器在 `localhost:3000` 正常启动。`josh` 的 nREPL 服务器在 `localhost:7888` 也成功启动并打印了日志。
*   **结论**: 两个核心服务的主进程都在运行，但问题出在它们之间的通信环节。

### 2. WebSocket 客户端 URL 分析

*   **目标**: 确定浏览器端的 `scittle.nrepl.js` 是否试图连接到正确的地址。
*   **操作**: 检查浏览器控制台的错误信息，发现它尝试连接 `ws://localhost:9999/`。
*   **分析**: 这个路径表明，`scittle.nrepl.js` 期望连接到一个“裸”的 WebSocket 服务器（不包含 URL 路径），这与 `josh` 的 `start-ws-server!` 函数的行为一致。然而，`scittle.nrepl.js` 的源码显示它会硬编码 `/_nrepl` 路径。
*   **修复**: 修改 `public/scittle/scittle.nrepl.js`，移除了 URL 构建中的 `/_nrepl` 路径，使其直接连接到 `ws://localhost:9999`。
*   **结果**: 错误信息变为 `ws://localhost:9999/`，确认修复成功，但连接仍然被拒绝。

### 3. 服务端启动脚本调试

*   **目标**: 确保 `josh` 的 WebSocket 服务器确实在端口 9999 上监听。
*   **问题**: `josh` 的 `start-ws-server!` 函数在被调用时，如果成功，不会打印“已启动”的日志，只有 nREPL 服务器会。这使得难以确认 WebSocket 服务器是否真的在运行。
*   **假设**: `scripts/start-repl.js` 脚本可能没有正确地让 `josh` 进程持续运行，导致 WebSocket 服务器在启动前就被终止。
*   **修复**: 修改 `scripts/start-repl.js`，将 `spawn` 的 `stdio` 选项从 `'inherit'` 改为 `'pipe'`，并添加了 `stdout` 和 `stderr` 的管道，以确保 `start-repl.js` 脚本能正确地将 `josh` 的日志输出到控制台，并保持 `josh` 进程的生命周期。
*   **结果**: `josh` 的日志（包括 `nREPL server started...`）能正确显示，但 `ERR_CONNECTION_REFUSED` 错误依然存在。这表明问题更深层。

### 4. 服务端端口配置审查

*   **目标**: 确定 `josh` 是否真的被配置为在端口 9999 上启动 WebSocket 服务器。
*   **分析**: `josh.cljs` 中的 `run-servers` 函数首先会读取 `.nrepl.edn` 配置文件。对于 WebSocket 端口，它会查找 `:ws-port` key。如果找不到，它会调用 `get-free-port` 来动态获取一个可用端口。
*   **假设**: 尽管 `start-repl.js` 脚本期望使用 9999，`josh` 可能因为配置问题而使用了不同的端口。
*   **修复**: 在项目根目录的 `.nrepl.edn` 文件中明确添加了 WebSocket 端口配置：
    ```edn
    {:port 7888
     :ws-port 9999}
    ```
*   **结果**: 这是最终解决问题的步骤。在应用此配置并重启服务后，WebSocket 连接成功建立。

## 根本原因

问题的根本原因在于 `josh` 的 WebSocket 服务器端口配置。尽管我们的启动脚本和前端代码都硬编码了端口 9999，但我们没有在 `josh` 的官方配置文件 (`.nrepl.edn`) 中声明这一点。因此，`josh` 在启动时，由于找不到 `:ws-port` 配置，它会尝试动态分配一个随机的空闲端口，而不是我们期望的 9999。这导致了前端试图连接一个未在监听的端口，从而引发 `ERR_CONNECTION_REFUSED` 错误。

## 经验总结

1.  **信赖官方配置**: 对于像 `josh` 这样的工具，应优先使用其提供的配置文件（如 `.nrepl.edn`）来设置关键参数，而不是仅仅依赖启动脚本或客户端代码中的硬编码值。
2.  **日志的重要性**: 详细的日志是诊断问题的关键。在本次排查中，`josh` 对 nREPL 服务器启动的明确日志，与 WebSocket 服务器启动日志的缺失，形成了鲜明对比，这为定位问题提供了重要线索。
3.  **进程管理**: 在通过子进程启动外部服务时，确保父脚本正确管理子进程的生命周期（`stdio`, `detached` 等）至关重要，否则可能导致子服务意外终止。
4.  **从客户端到服务端**: 在排查网络连接问题时，应从客户端（浏览器）的错误信息开始，逐步追溯到服务端的启动和配置，系统地验证每一个环节。
5.  **阅读源码**: 当文档不足时，阅读工具的源码是理解其内部工作原理和解决疑难杂症的最有效方法。
