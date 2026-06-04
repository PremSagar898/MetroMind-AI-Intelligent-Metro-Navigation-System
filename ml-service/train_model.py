"""
train_model.py
Trains Random Forest models for congestion and delay prediction.
Run: python train_model.py
"""
import pandas as pd
import numpy as np
import joblib
import os
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
from sklearn.model_selection import train_test_split
from sklearn.metrics import classification_report, mean_absolute_error
from sklearn.preprocessing import LabelEncoder

# Load dataset
df = pd.read_csv("data/metro_training_data.csv")

FEATURES = ["station_id", "hour", "day_of_week", "month"]
X = df[FEATURES]

# --- Model 1: Congestion Classifier (LOW / MEDIUM / HIGH) ---
y_class = df["congestion_label"]
X_train, X_test, y_train, y_test = train_test_split(X, y_class, test_size=0.2, random_state=42)

clf = RandomForestClassifier(n_estimators=100, max_depth=8, random_state=42, n_jobs=-1)
clf.fit(X_train, y_train)
y_pred = clf.predict(X_test)
print("=== Congestion Classifier ===")
print(classification_report(y_test, y_pred, target_names=["LOW","MEDIUM","HIGH"]))

# --- Model 2: Delay Probability Regressor ---
y_delay = df["delay_probability"]
X_train2, X_test2, y_train2, y_test2 = train_test_split(X, y_delay, test_size=0.2, random_state=42)

reg = RandomForestRegressor(n_estimators=100, max_depth=8, random_state=42, n_jobs=-1)
reg.fit(X_train2, y_train2)
y_pred2 = reg.predict(X_test2)
print(f"\n=== Delay Regressor MAE: {mean_absolute_error(y_test2, y_pred2):.4f} ===")

# Save models
os.makedirs("models", exist_ok=True)
joblib.dump(clf, "models/congestion_classifier.pkl")
joblib.dump(reg,  "models/delay_regressor.pkl")
print("\nModels saved to models/")
