# 霧中的金門 — 多人連線版

## 需求
- Java 21+（伺服器端）
- 任何現代瀏覽器（玩家端，無需安裝）

---

## 快速啟動

### 伺服器（單台機器即可，支援多場遊戲同時進行）

```bash
# macOS / Linux
chmod +x run.sh
./run.sh              # port 8765（預設）
./run.sh 9000         # 自訂 port
./run.sh 8765 --silent   # 隱藏 server console log

# Windows
run.bat
run.bat 9000
run.bat 8765 --silent
```

啟動後看到：
```
WebSocket 伺服器啟動 → ws://0.0.0.0:8765
瀏覽器連入 → http://<你的IP>:8766
支援單伺服器多場遊戲同時進行（每場房間最多 12 人）
```

一台伺服器、一個 port，就能同時容納多場互不干擾的遊戲（每場各自最多 12 人）。

### 玩家端（任何電腦，用瀏覽器）
```
http://<伺服器IP>:8766
```

進入頁面後會看到兩個選項：

| 選項 | 說明 |
|------|------|
| **主持一場遊戲** | 建立一個新房間，系統會給你一個 **6 位數代碼**（例：`103654`），並自動成為該房間的主持人 |
| **加入一場遊戲** | 輸入別人給你的 6 位數代碼，加入該場進行中的房間 |

- 主持人建立房間後，畫面會顯示房間代碼，把它分享給其他玩家即可。
- 同一伺服器上，每個「進行中」的房間代碼皆不重複；房間內所有人都離線後，代碼會被自動釋放回收，之後可能被新房間重複使用。
- 用錯誤的代碼加入、或加入已滿（12人）的房間，會顯示錯誤訊息並可重新輸入。
- 每個房間有自己獨立的主持人、座位、回合與遊戲狀態，完全互不影響。
- 房間內主持人斷線後，由下一位已連線玩家自動繼承主持人身份（與單場遊戲版本行為相同）。

---

## Console 可見性控制

`Main.java` 中：
```java
public static boolean CONSOLE_VISIBLE = true;   // 改 false 靜音
```

或啟動時加 `--silent` 參數。

---

## 架構說明

```
jinmen/
├── Main.java                      ← 啟動入口（port + --silent）
│
├── model/                         ← 純資料模型（不變）
├── engine/                        ← 遊戲邏輯（不變，每房間各自一個實例）
├── event/                         ← 事件紀錄（不變）
├── util/                          ← ANSI 工具（不變）
│
├── server/
│   ├── GameServer.java            ← 伺服器入口：接受連線、WebSocket 升級
│   ├── RoomManager.java           ← 管理所有進行中房間，產生/查詢/回收 6 位數代碼
│   ├── GameRoom.java              ← 單一房間：座位、主持人、GameEngine、廣播（取代舊版 GameServer 的遊戲邏輯）
│   ├── ClientHandler.java         ← 每個連線的處理執行緒；連線後先等待 host/joinRoom 才分配房間
│   ├── PlayerSlot.java            ← 座位狀態（房間內 1-12）
│   ├── WsFrame.java               ← RFC 6455 WebSocket 幀編解碼
│   ├── WsHandshake.java           ← HTTP → WebSocket 升級握手
│   ├── HttpFileServer.java        ← 靜態 HTTP 伺服器（提供 client.html）
│   ├── GameStateSerializer.java   ← GameState → JSON
│   └── Msg.java                   ← 訊息格式常數與工具
│
└── ui/
    └── ConsoleOutput.java         ← 可切換的 server console 輸出
```

`client.html`  — Three.js 3D 場景 + WebSocket 客戶端（單一檔案，含主持/加入房間的大廳畫面）

### 多房間運作方式
- `GameServer` 只負責接受 TCP 連線與 WebSocket 升級，不再直接持有遊戲狀態。
- 每個連線建立後，必須先送出 `host` 或 `joinRoom` 訊息，才會被 `RoomManager` 分配進對應的 `GameRoom`。
- `GameRoom` 是原本單場版 `GameServer` 的遊戲邏輯（座位管理、主持人權限、指令分派、廣播）搬移後的結果，每個房間各自一份，彼此完全隔離。
- `RoomManager` 確保所有「進行中」房間的 6 位數代碼不重複，並在房間內所有人斷線後自動回收代碼。

---

## 網路協定（WebSocket，JSON）

### Client → Server（連線後，尚未分配房間時）
| type | 說明 |
|------|------|
| `host` | 建立新房間並自動成為主持人（帶 name） |
| `joinRoom` | 以 6 位數代碼加入既有房間（帶 code, name） |

連線後若未送出以上兩者之一，其他訊息會被忽略；伺服器不會自動分配房間。

### Server → Client（分配房間結果）
| type | 說明 |
|------|------|
| `welcome` | 加入成功，告知 seat 號、是否為主持人、目前主持人座位、房間代碼（`code`） |
| `joinError` | `joinRoom` 失敗（代碼不存在或房間已滿），帶錯誤訊息 `msg` |

### Server → Client（房間內，與原單場版相同，但僅廣播給同房間玩家）
| type | 說明 |
|------|------|
| `state` | 完整遊戲狀態（每次操作後廣播） |
| `chat` | 聊天訊息 |
| `win` | 遊戲結束 |
| `playerList` | 該房間內連線玩家清單 |
| `hostTransfer` | 主持人斷線後轉移通知 |
| `error` | 操作被拒絕或指令錯誤 |

### Client → Server（已加入房間後）
| type | 說明 |
|------|------|
| `join` | 更新自己的顯示名稱（帶 name） |
| `cmd` | 遊戲操作（見下表） |
| `chat` | 聊天 |

### 遊戲指令（cmd 欄位）
| cmd | 說明 |
|-----|------|
| `n` | 推進夜間步驟 |
| `c` | 砲擊事件 |
| `s` | 工兵防禦保護 |
| `es` | 工兵緊急修復（帶 res） |
| `day` | 進入白天 |
| `r` | 手動調整資源（帶 res, delta） |
| `v` | 白天集體行動（帶 id, exileCcp, tied, portHit） |
| `e` | 玩家出局/復活（帶 pid） |
| `t` | 嫌疑標記（帶 pid） |
| `next` | 下一回合 |
| `win` | 立即勝負判定 |
| `reset` | 重置遊戲 |

---

## Three.js 視覺效果
- 動態海面波浪（頂點動畫）
- 霧氣粒子系統（500粒子漂移）
- 燈塔旋轉光束
- 漂浮砲彈（砲擊時加速+爆炸橘光）
- 補給士兵行進（3名小人）
- 金色星點天空
- 砲擊紅色閃爍全畫面效果