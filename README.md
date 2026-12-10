# StockApp

串接[臺灣證券交易所 OpenAPI](https://openapi.twse.com.tw/)，以卡片列表顯示上市個股的日成交資訊。

> Demo 影片：[YouTube](https://youtube.com/shorts/LiI2g-i4hsM?feature=share)

## 功能

- 合併三支 API 顯示個股：`STOCK_DAY_ALL`（日成交）、`STOCK_DAY_AVG_ALL`（月平均價）、`BWIBBU_ALL`（本益比等）
- 收盤價高於月平均價為紅字，低於為綠字；漲跌價差正為紅字，負為綠字
- 右上角 icon 開啟 bottom sheet 排序，預設降序
- 點選卡片以 Dialog 顯示本益比、殖利率(%)、股價淨值比
- Compose 自訂元件、列表動畫與骨架屏、深色模式、橫屏、單元測試與 UI 測試

## 架構

MVVMI + Clean Architecture，使用 Compose、Hilt、Retrofit、Coroutines。

```
View (Compose) ──Intent──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ Retrofit
               ◀─State / Event─┘
```

| 套件 | 說明 |
|---|---|
| `ui/` | 畫面與元件 |
| `viewmodel/` | State、Intent、Event 與 ViewModel |
| `usecase/` | 取得與排序 |
| `repository/` | 合併三支 API |
| `api/`、`datasource/` | Retrofit 與 DTO |

## 建置與測試

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest          # 單元測試
./gradlew :app:connectedDebugAndroidTest  # UI 測試，需連接裝置或模擬器
```