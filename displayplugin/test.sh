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
    "$src"/StockAplDeployment.java tests/host/*.java
java -cp "$out:$android" org.lineageos.ldy_an00.display.ThermalPolicyPublisherTest \
    stock-policy-assets/proprietary/stock-lcd-panel.json
# Each successful registration owns its process for life.
deployment=org.lineageos.ldy_an00.display.StockAplDeploymentTest
java -cp "$out" "$deployment" "$out" 2025-12-01 1767002547 1793106798
java -cp "$out" "$deployment" "$out" 2026-10-01 1793106798 1767002547
