// scripts/start-repl.js
// This script starts the Josh nREPL and WebSocket servers using the nbb CLI.

import { spawn } from 'child_process';
import { resolve, join } from 'node:path';
import { cwd } from 'node:process';
import { writeFile } from 'fs/promises';
import { fileURLToPath } from 'node:url';
import { dirname } from 'node:path';

const __dirname = fileURLToPath(dirname(import.meta.url));

const nreplPort = 7888;
const wsPort = 9999;
const nreplHost = "127.0.0.1";

console.log(`Attempting to start Josh nREPL server on ${nreplHost}:${nreplPort}`);
console.log(`Attempting to start Josh WebSocket server on port ${wsPort}`);

const joshCljsPath = resolve(__dirname, '../node_modules/cljs-josh/josh.cljs');
// Resolve nbb.cmd from the local node_modules/.bin directory for Windows
const nbbCommand = resolve(__dirname, '../node_modules/.bin/nbb.cmd');
const nbbArgs = [joshCljsPath];

console.log(`Executing: ${nbbCommand} ${nbbArgs.join(' ')}`);

const nbbProcess = spawn(nbbCommand, nbbArgs, {
    stdio: 'pipe', // Change to 'pipe' to have more control
    cwd: cwd(),
    shell: true,
    detached: false // Ensure the child process is tied to this script
});

// Pipe stdout and stderr from nbb process to this process's stdout/stderr
nbbProcess.stdout.on('data', (data) => {
    console.log(data.toString());
});
nbbProcess.stderr.on('data', (data) => {
    console.error(data.toString());
});

nbbProcess.on('error', (error) => {
    console.error(`Failed to start nbb process: ${error.message}`);
    console.error("Please ensure 'nbb' is installed globally or available in your PATH.");
    console.error("You can install it globally by running: npm install -g nbb");
    process.exit(1);
});

nbbProcess.on('exit', (code, signal) => {
    if (code !== 0) {
        console.error(`nbb process exited with code ${code}`);
        // The .nrepl-port file might not be written if josh.cljs fails to start.
        // We can try to write it here if we assume the ports were attempted,
        // but it's better if josh.cljs handles it.
        // For now, we'll assume if it exits non-zero, it failed.
    } else {
        console.log("nbb process finished.");
        // Assuming josh.cljs successfully wrote the .nrepl-port file upon clean exit.
    }
});

// Give nbb a moment to start up and potentially write the .nrepl-port file
// This is a bit of a race condition, ideally josh.cljs would write it immediately.
setTimeout(() => {
    // Check if .nrepl-port exists, if not, write it.
    // This is a fallback. The primary write should happen in josh.cljs
    // The original guide's script implies it should be written by this Node.js script.
    // However, the `cljs-josh` `josh.cljs` script itself writes this file.
    // We will rely on `josh.cljs` to write it.
    console.log("\n--- Josh REPL Services (likely) Started ---");
    console.log(`nREPL server: nrepl://${nreplHost}:${nreplPort}`);
    console.log(`WebSocket server: ws://localhost:${wsPort}`);
    console.log("Please connect your editor to the nREPL server.");
    console.log("Ensure your index.html has the correct SCITTLE_NREPL_WEBSOCKET_PORT.");
    console.log("-----------------------------------\n");
}, 1000); // 1 second delay

// Keep the script running as long as the nbb process is running
// This script itself doesn't need to keep running if nbb is a detached process
// but if it's a child process, keeping this alive keeps nbb alive if it's not fully detached.
// For simplicity, we'll let this script exit after spawning nbb,
// assuming nbb continues running in the background.
// If `stdio: 'inherit'` makes it block, then this script will effectively wait.
// If nbb detaches itself, this script can exit.
// The original guide's script used `process.stdin.resume()` to keep it alive.
// Let's keep this script alive by waiting for the nbb process.
nbbProcess.on('close', () => {
    console.log("Josh REPL services have stopped.");
    process.exit(0); // Exit this script when nbb process closes
});

// Handle graceful shutdown of this script
process.on('SIGINT', () => {
    console.log("\nReceived SIGINT. Stopping nbb process...");
    nbbProcess.kill('SIGINT'); // Forward SIGINT to nbb
    // Add a timeout to force kill if it doesn't stop gracefully
    setTimeout(() => {
        console.log("Forcing nbb process to stop...");
        nbbProcess.kill('SIGKILL');
        process.exit(0);
    }, 5000);
});
