@echo on
cd /d "%~dp0"
echo Starting Clojure MCP Server...
echo Using port 7888 with project directory: %CD%
clojure -X:mcp :port 7888 :project-dir "."
echo MCP Server stopped.
pause
