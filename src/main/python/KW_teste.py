import os
import numpy as np
import pandas as pd
from scipy.stats import kruskal

ROOT_DIR = r"D:\Mestrado\MATsim\Resultados 1"

groups = {}

for method in os.listdir(ROOT_DIR):

    method_path = os.path.join(ROOT_DIR, method)

    if not os.path.isdir(method_path):
        continue

    scores = []

    for run in os.listdir(method_path):

        run_path = os.path.join(method_path, run)

        score_file = os.path.join(run_path, "scorestats.csv")

        if not os.path.exists(score_file):
            continue

        try:

            df = pd.read_csv(
                score_file,
                sep=";"
            )

            final_score = df["avg_executed"].iloc[-1]

            scores.append(final_score)

        except Exception as e:

            print(f"Erro em {score_file}")
            print(e)

    if len(scores) > 0:
        groups[method] = scores

# =======================================================
# Estatísticas descritivas
# =======================================================

print("\n=== Estatísticas Descritivas ===\n")

for method, values in groups.items():

    values = np.array(values)

    print(
        f"{method:10s}"
        f" N={len(values):2d}"
        f" Mean={np.mean(values):.4f}"
        f" Median={np.median(values):.4f}"
        f" Std={np.std(values, ddof=1):.4f}"
    )

# =======================================================
# Kruskal-Wallis
# =======================================================

samples = [groups[g] for g in groups]

H, p = kruskal(*samples)

n = sum(len(v) for v in groups.values())
k = len(groups)

eta2 = (H - k + 1) / (n - k)

print("\n=== Kruskal-Wallis ===")

print(f"H = {H:.4f}")
print(f"p = {p:.6f}")
print(f"eta²(H) = {eta2:.4f}")

if p < 0.05:
    print("\nDiferença estatisticamente significativa.")
else:
    print("\nNenhuma diferença estatisticamente significativa.")
