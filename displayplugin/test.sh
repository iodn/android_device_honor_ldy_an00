#!/bin/bash
# SPDX-License-Identifier: Apache-2.0
set -eu
types="$(realpath "${1:?Pass the frameworks/base checkout}")/services/core/java/com/android/server/display/plugin/types"
android="$(realpath "${2:?Pass the host android-all jar}")"
cd "$(dirname "$0")"
src=src/org/lineageos/ldy_an00/display
out=$(mktemp -d)
trap 'rm -r "$out"' EXIT
javac --release 17 -cp "$android" -d "$out" \
    "$types"/{BrightnessThermalPolicy,HdrBrightnessMetadata}.java \
    "$src"/{ThermalPolicyPublisher,StockLcdPolicy,StockLcdPanel,StockLcdPanelLoader}.java \
    "$src"/{StockLcdCapController,StockLcdCapAggregator,StockAplPolicy,StockAplPanel}.java \
    "$src"/{StockHdrCurve,StockFirstScreenDelay,StockThermalLevelEngine}.java \
    tests/host/ThermalPolicyPublisherTest.java
java -cp "$out:$android" org.lineageos.ldy_an00.display.ThermalPolicyPublisherTest \
    stock-policy-assets/proprietary/stock-lcd-panel.json
