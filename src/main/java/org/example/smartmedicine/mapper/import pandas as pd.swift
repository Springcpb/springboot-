import pandas as pd

data = {
    "N1": [1, 2, 3],
    "N2": [2, 3, 4]
}

df = pd.DataFrame(data, index=["a", "b", "c"])
print("原始DataFrame：")
print(df)
print("-" * 25)

df = df.reindex(["a", "c", "e"])
print("重置索引后的DataFrame：")
print(df)