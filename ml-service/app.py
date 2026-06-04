"""
app.py — MetroMind AI ML Microservice
Serves congestion and delay predictions via REST API.
"""
from flask import Flask, request, jsonify
import joblib
import numpy as np
import os
from datetime import datetime

app = Flask(__name__)

# Load models at startup
BASE = os.path.dirname(__file__)
try:
    congestion_model = joblib.load(os.path.join(BASE, "models/congestion_classifier.pkl"))
    delay_model      = joblib.load(os.path.join(BASE, "models/delay_regressor.pkl"))
    print("Models loaded successfully.")
except FileNotFoundError:
    print("WARNING: Models not found. Run train_model.py first.")
    congestion_model = None
    delay_model      = None

LABEL_MAP = {0: "LOW", 1: "MEDIUM", 2: "HIGH"}
WEIGHT_MAP = {"LOW": 1.0, "MEDIUM": 1.2, "HIGH": 1.5}

def get_features(station_id, hour, day_of_week):
    month = datetime.now().month
    return [[station_id, hour, day_of_week, month]]


@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok", "models_loaded": congestion_model is not None})


@app.route("/predict/congestion", methods=["POST"])
def predict_congestion():
    """
    Input:  { "hour": int, "day_of_week": int }
    Output: { "weights": { "station_id": weight_float, ... } }
    Predicts congestion for all stations (1-60) and returns weights.
    """
    if congestion_model is None:
        return jsonify({"weights": {}}), 503

    data       = request.get_json()
    hour       = data.get("hour", datetime.now().hour)
    day_of_week= data.get("day_of_week", datetime.now().weekday() + 1)

    weights = {}
    for station_id in range(1, 61):
        features = get_features(station_id, hour, day_of_week)
        label_idx = congestion_model.predict(features)[0]
        label     = LABEL_MAP.get(int(label_idx), "LOW")
        weights[station_id] = WEIGHT_MAP[label]

    return jsonify({"weights": weights})


@app.route("/predict/delay", methods=["POST"])
def predict_delay():
    """
    Input:  { "station_ids": [int, ...], "hour": int }
    Output: { "delay_probability": float, "level": str }
    """
    if delay_model is None:
        return jsonify({"delay_probability": 0.1, "level": "LOW"}), 503

    data        = request.get_json()
    station_ids = data.get("station_ids", [])
    hour        = data.get("hour", datetime.now().hour)
    day_of_week = datetime.now().weekday() + 1

    if not station_ids:
        return jsonify({"delay_probability": 0.1, "level": "LOW"})

    probs = []
    for sid in station_ids:
        features = get_features(sid, hour, day_of_week)
        prob = float(delay_model.predict(features)[0])
        probs.append(prob)

    avg_prob = float(np.mean(probs))
    level = "HIGH" if avg_prob > 0.65 else "MEDIUM" if avg_prob > 0.35 else "LOW"

    return jsonify({"delay_probability": round(avg_prob, 3), "level": level})


@app.route("/predict/peak-hours", methods=["GET"])
def predict_peak_hours():
    """Returns predicted congestion level per hour for a given station."""
    station_id  = request.args.get("station_id", 11, type=int)
    day_of_week = request.args.get("day", 1, type=int)
    result = []

    for hour in range(24):
        if congestion_model:
            features  = get_features(station_id, hour, day_of_week)
            label_idx = congestion_model.predict(features)[0]
            label     = LABEL_MAP.get(int(label_idx), "LOW")
        else:
            label = "LOW"
        result.append({"hour": hour, "congestion": label})

    return jsonify(result)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=False)
