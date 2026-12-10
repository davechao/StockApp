# StockApp

串接[臺灣證券交易所 OpenAPI](https://openapi.twse.com.tw/)，以卡片列表顯示上市個股的日成交資訊。

> Demo 影片：[YouTube](https://youtube.com/shorts/LiI2g-i4hsM?feature=share)

## 功能

- 顯示台灣證交所上市個股列表（代號、名稱、收盤價、漲跌價差等）
- 依收盤價與月平均價比較，以紅 / 綠色標示漲跌
- 可依代號、漲跌、成交量排序
- 點選個股查看本益比、殖利率、股價淨值比
- 支援下拉刷新、深色模式與橫屏

## 架構

MVI + Clean Architecture，使用 Compose、Hilt、Retrofit、Coroutines。

採單向資料流，流程如下：

1. View（Compose）只負責顯示 State，使用者操作一律以 Intent 送給 ViewModel。
2. ViewModel 收到 Intent 後，透過 UseCase → Repository → API 取得資料。
3. 資料依原路回到 ViewModel，由 ViewModel 更新 State；需要一次性提示（例如: Snackbar）時則送出 Effect。
4. View 收集 State 與 Effect 並重新繪製。

State 只由 ViewModel 修改，View 不會直接改動資料。

## 建置與測試

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest          # 單元測試
./gradlew :app:connectedDebugAndroidTest  # UI 測試，需連接裝置或模擬器
```