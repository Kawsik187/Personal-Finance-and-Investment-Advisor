import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import seaborn as sns
from sklearn.datasets import load_iris
from pandas.plotting import scatter_matrix

print("=" * 80)
print("IRIS DATASET EXPLORATION")
print("=" * 80)

# --- 1. Loading Dataset ---
print("\n1. LOADING IRIS DATASET FROM SKLEARN")
print("-" * 80)
iris = load_iris()
df_iris = pd.DataFrame(data=iris.data, columns=iris.feature_names)
df_iris['species'] = iris.target
df_iris['species_name'] = df_iris['species'].map({0: 'setosa', 1: 'versicolor', 2: 'virginica'})

print("✓ Dataset loaded successfully")
print(f" Shape: {df_iris.shape}")

# Save and reload check
df_iris.to_csv('iris_data.csv', index=False)
df_csv = pd.read_csv('iris_data.csv')
print(f"✓ From CSV: {df_csv.shape}")

# --- 2. Data Preview & Info ---
print("\n3. FIRST 10 ROWS OF IRIS DATASET")
print("-" * 80)
print(df_iris.head(10).to_string(index=False))

print("\n4. DATASET INFORMATION")
print("-" * 80)
print(f"Total Records: {len(df_iris)}")
print(f"Total Features: {len(df_iris.columns)}")
print(f"\nColumn Names and Data Types:")
print(df_iris.dtypes)
print(f"\nMissing Values:")
print(df_iris.isnull().sum())

# --- 3. Statistics ---
print("\n5. DESCRIPTIVE STATISTICS")
print("-" * 80)
print(df_iris.describe())

print("\n6. STATISTICS BY SPECIES")
print("-" * 80)
print(df_iris.groupby('species_name').describe())

print("\n7. CORRELATION MATRIX")
print("-" * 80)
numeric_cols = df_iris.select_dtypes(include=[np.number]).columns[:4]
correlation_matrix = df_iris[numeric_cols].corr()
print(correlation_matrix)

print("\n8. ADDITIONAL STATISTICAL MEASURES")
print("-" * 80)
for col in numeric_cols:
    print(f"\n{col}:")
    print(f" Mean:      {df_iris[col].mean():.3f}")
    print(f" Median:    {df_iris[col].median():.3f}")
    print(f" Mode:      {df_iris[col].mode()[0]:.3f}")
    print(f" Std Dev:   {df_iris[col].std():.3f}")
    print(f" Variance:  {df_iris[col].var():.3f}")
    print(f" Skewness:  {df_iris[col].skew():.3f}")
    print(f" Kurtosis:  {df_iris[col].kurtosis():.3f}")
    print(f" Range:     {df_iris[col].max() - df_iris[col].min():.3f}")
    print(f" IQR:       {df_iris[col].quantile(0.75) - df_iris[col].quantile(0.25):.3f}")

# --- 4. Visualization ---
# Setting up a large figure for multiple subplots
fig = plt.figure(figsize=(15, 18))

# Plot 1: Box plots for all features
ax1 = plt.subplot(3, 2, 1)
df_iris[numeric_cols].plot(kind='box', ax=ax1, patch_artist=True)
ax1.set_title('Box Plot - All Features', fontsize=12, fontweight='bold')
ax1.set_ylabel('Measurements (cm)')
ax1.grid(axis='y', alpha=0.3)

# Plot 2: Violin plot by species
ax2 = plt.subplot(3, 2, 2)
df_melted = df_iris.melt(id_vars=['species_name'], value_vars=numeric_cols[:2])
sns.violinplot(data=df_melted, x='variable', y='value', hue='species_name', ax=ax2)
ax2.set_title('Violin Plot - Sepal Measurements by Species', fontsize=12, fontweight='bold')
ax2.set_ylabel('Measurements (cm)')

# Plot 3: Correlation Heatmap
ax3 = plt.subplot(3, 2, 3)
sns.heatmap(correlation_matrix, annot=True, fmt='.2f', cmap='coolwarm', square=True, ax=ax3)
ax3.set_title('Correlation Heatmap', fontsize=12, fontweight='bold')

# Plot 4: Scatter Matrix (using the pairplot style)
# Note: scatter_matrix doesn't always play nice with subplots, so we use a simplified version here
ax4 = plt.subplot(3, 2, 4)
ax4.set_title('Scatter Matrix (Placeholder)', fontsize=12, fontweight='bold')
sns.scatterplot(data=df_iris, x='petal length (cm)', y='petal width (cm)', hue='species_name', ax=ax4)

# Plot 5 & 6: Distribution histograms
for i, col in enumerate(numeric_cols[:2]): # Plotting first two to fit the grid
    ax = plt.subplot(3, 2, 5 + i)
    df_iris[col].hist(bins=20, edgecolor='black', ax=ax, alpha=0.7)
    ax.set_title(f'Distribution of {col}', fontsize=10, fontweight='bold')
    ax.set_xlabel('Measurement (cm)')
    ax.set_ylabel('Frequency')

plt.tight_layout()
plt.savefig('lab3_iris_exploration.png', dpi=300, bbox_inches='tight')
print("\n✓ Visualization saved to: lab3_iris_exploration.png")

print("\n9. SPECIES DISTRIBUTION")
print("-" * 80)
print(df_iris['species_name'].value_counts())

print("\n" + "=" * 80)
print("ANALYSIS COMPLETE")
print("=" * 80)
