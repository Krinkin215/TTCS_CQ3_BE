import pandas #đọc file csv nhanh
from sklearn.model_selection import train_test_split
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score, classification_report
import joblib #tải, mở file .pkl

df = pandas.read_csv("train.csv")

X = df[[
    "responseTime",
    "correctCount",
    "incorrectCount",
    "rememberRate",
    "daysSinceLastLearn"
]]

Y = df["isCorrect"]

X_train, X_test, Y_train, Y_test = train_test_split(X, Y, test_size=0.2, random_state=71)
#80% train, 20% test, 71 const để cố định bộ trộn ngẫu nhiên

model = LogisticRegression(max_iter=1000) #thử 1000 lần
model.fit(X_train, Y_train) #dò các trọng số w

Y_pred = model.predict(X_test) #kết quả máy dự đoán
print("Accuracy:", accuracy_score(Y_test, Y_pred)) #tỉ lệ đoán đúng
print(classification_report(Y_test, Y_pred))
#Precision: Trong những ca máy đoán là "Quên", thì có bao nhiêu ca thực sự là "Quên"
#Recall: Trong tất cả những ca thực sự "Quên", máy đã tìm ra được bao nhiêu ca
#F1-score:Con số trung bình kết hợp cả Precision và Recall. F1 càng cao thì model càng chính xác

joblib.dump(model, "model.pkl")
