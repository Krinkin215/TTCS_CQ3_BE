import random
import csv
import os

def generate_row():
    correctCount = random.randint(0, 15)
    incorrectCount = random.randint(0, 15)

    total = correctCount + incorrectCount
    rememberRate = (correctCount + 1) / (total + 2)

    responseTime = round(random.uniform(1.0, 10.0), 2)
    daysSinceLastLearn = random.randint(0, 30)

    probCorrect = rememberRate * (1 - daysSinceLastLearn / 40)
    isCorrect = 1 if random.random() < probCorrect else 0

    return [
        responseTime,
        correctCount,
        incorrectCount,
        round(rememberRate, 2),
        daysSinceLastLearn,
        isCorrect
    ]


# 🔥 LẤY ĐÚNG ĐƯỜNG DẪN FILE train.csv
current_dir = os.path.dirname(__file__)
file_path = os.path.join(current_dir, "train.csv")

print("Đang ghi file tại:", file_path)

with open(file_path, "w", newline="") as f:
    writer = csv.writer(f)

    writer.writerow([
        "responseTime",
        "correctCount",
        "incorrectCount",
        "rememberRate",
        "daysSinceLastLearn",
        "isCorrect"
    ])

    for _ in range(100000):
        writer.writerow(generate_row())

print("✅ Done! Đã ghi vào train.csv")