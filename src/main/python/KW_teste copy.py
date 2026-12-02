import os
import numpy as np
import pandas as pd
from scipy.stats import kruskal, bootstrap
import matplotlib.pyplot as plt

# ======================================================
# CONFIGURAÇÃO
# ======================================================

ROOT_DIR = r"D:\Mestrado\MATsim\Resultados 1"

STM_METHODS = [
    "STM1",
    "STM2",
    "STM3",
    "STM4",
    "STM5",
    "STM8",
    "STM9"
]

# ======================================================
# LEITURA DOS DADOS
# ======================================================

groups = {}

for method in STM_METHODS:

    method_path = os.path.join(ROOT_DIR, method)

    if not os.path.exists(method_path):
        print(f"Aviso: {method} não encontrado.")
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

            print(f"Erro ao processar {score_file}")
            print(e)

    groups[method] = scores

# ======================================================
# ESTATÍSTICAS DESCRITIVAS
# ======================================================

print("\n=== Estatísticas Descritivas ===\n")

summary = []

for method, values in groups.items():

    values = np.array(values)

    mean = np.mean(values)
    median = np.median(values)
    std = np.std(values, ddof=1)

    ci = bootstrap(
        (values,),
        np.mean,
        confidence_level=0.95,
        n_resamples=10000,
        method="percentile",
        random_state=42
    )

    ci_low = ci.confidence_interval.low
    ci_high = ci.confidence_interval.high

    summary.append([
        method,
        len(values),
        mean,
        median,
        std,
        ci_low,
        ci_high
    ])

summary_df = pd.DataFrame(
    summary,
    columns=[
        "Method",
        "N",
        "Mean",
        "Median",
        "Std",
        "CI95_Low",
        "CI95_High"
    ]
)

print(summary_df.sort_values("Method"))

# ======================================================
# KRUSKAL-WALLIS
# ======================================================

samples = [groups[m] for m in STM_METHODS if m in groups]

H, p = kruskal(*samples)

n = sum(len(x) for x in samples)
k = len(samples)

eta2 = (H - k + 1) / (n - k)

print("\n=== Kruskal-Wallis ===")

print(f"H       = {H:.4f}")
print(f"p-value = {p:.6f}")
print(f"eta²(H) = {eta2:.4f}")

if p < 0.05:
    print("Resultado: diferenças significativas encontradas.")
else:
    print("Resultado: nenhuma diferença significativa encontrada.")

# ======================================================
# DUNN POST-HOC
# ======================================================

try:

    import scikit_posthocs as sp

    data = []

    for method in STM_METHODS:

        if method not in groups:
            continue

        for value in groups[method]:

            data.append([method, value])

    data = pd.DataFrame(
        data,
        columns=["method", "score"]
    )

    dunn = sp.posthoc_dunn(
        data,
        val_col="score",
        group_col="method",
        p_adjust="holm"
    )

    print("\n=== Dunn Post-Hoc (Holm) ===\n")
    print(dunn)

    dunn.to_csv("dunn_posthoc.csv")

except ImportError:

    print(
        "\nInstale o pacote para o pós-teste:\n"
        "pip install scikit-posthocs"
    )

# ======================================================
# BOXPLOT
# ======================================================

plt.figure(figsize=(10, 6))

plt.boxplot(
    [groups[m] for m in STM_METHODS if m in groups],
    labels=[m for m in STM_METHODS if m in groups]
)

plt.ylabel("Final avg_executed")
plt.title("STM Configurations")

plt.grid(True, alpha=0.3)

plt.tight_layout()

plt.savefig(
    "stm_kruskal_boxplot.png",
    dpi=300
)

plt.show()

print("\nBoxplot salvo como stm_kruskal_boxplot.png")

# ======================================================
# EXPORTA RESUMO
# ======================================================

summary_df.to_csv(
    "stm_summary_statistics.csv",
    index=False
)

print("\nResumo salvo em stm_summary_statistics.csv")