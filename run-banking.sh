#!/bin/bash
set -e

cd "$(dirname "$0")"

bash .devcontainer/start-desktop.sh

export DISPLAY=:1

mvn javafx:run