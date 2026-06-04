"""
generate_dataset.py
Generates synthetic Hyderabad Metro training data.
Run once: python generate_dataset.py
"""
import pandas as pd
import numpy as np
import os

np.random.seed(42)
N = 10000

PEAK_HOURS    = [8, 9, 10, 17, 18, 19, 20]
WEEKEND_DAYS  = [6, 7]
BUSY_STATIONS = [11, 20, 45, 46]  # Ameerpet, MGBS, Hitec City, Raidurg

records = []
for _ in range(N):
    station_id  = np.random.randint(1, 60)
    hour        = np.random.randint(0, 24)
    day_of_week = np.random.randint(1, 8)
    month       = np.random.randint(1, 13)

    base_congestion = 0.2
    if hour in PEAK_HOURS:           base_congestion += 0.5
    if station_id in BUSY_STATIONS:  base_congestion += 0.2
    if day_of_week in WEEKEND_DAYS:  base_congestion -= 0.1
    if hour >= 22 or hour <= 5:      base_congestion -= 0.2

    noise = np.random.normal(0, 0.1)
    score = np.clip(base_congestion + noise, 0, 1)

    if score < 0.35:   label = 0  # LOW
    elif score < 0.65: label = 1  # MEDIUM
    else:              label = 2  # HIGH

    delay_prob = np.clip(score * 0.8 + np.random.normal(0, 0.05), 0, 1)

    records.append({
        "station_id":  station_id,
        "hour":        hour,
        "day_of_week": day_of_week,
        "month":       month,
        "congestion_score": round(score, 3),
        "congestion_label": label,
        "delay_probability": round(delay_prob, 3)
    })

df = pd.DataFrame(records)
os.makedirs("data", exist_ok=True)
df.to_csv("data/metro_training_data.csv", index=False)
print(f"Dataset saved: {len(df)} records")
print(df["congestion_label"].value_counts())
