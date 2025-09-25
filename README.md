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
