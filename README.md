# 🔐 Encrypted Chat (Java Swing + Sockets + AES)

A two-party desktop chat application with a WhatsApp-style dark UI. A **Server** and a **Client** talk over a TCP socket, and every message is **AES-encrypted and Base64-encoded** before it travels over the network, so anyone sniffing the connection sees only scrambled text.

> A learning project demonstrating socket programming, multithreaded GUIs, and symmetric encryption in Java.

---

## 🎨 Colour Legend (used in all diagrams)

| Colour | Meaning |
|:------:|---------|
| 🟦 Cyan | User interface (Swing) |
| 🟧 Orange | Encryption / decryption / encoding |
| 🟪 Purple | Network / sockets |
| 🟩 Green | Readable plain text |
| 🟥 Red | Unreadable cipher text |

---

## ⚡ The Big Picture in 4 Steps

```mermaid
flowchart LR
    A["✍️ 1. TYPE<br/>User writes<br/>'Hello'"]:::plain
    B["🔐 2. ENCRYPT<br/>AES + Base64<br/>'k3J9x...=='"]:::cipher
    C["🌐 3. SEND<br/>TCP socket<br/>port 3000"]:::net
    D["🔓 4. DECRYPT<br/>Other side reads<br/>'Hello'"]:::plain

    A ==> B ==> C ==> D

    classDef plain  fill:#e8f5e9,stroke:#43a047,stroke-width:3px,color:#1b5e20
    classDef cipher fill:#ffebee,stroke:#e53935,stroke-width:3px,color:#b71c1c
    classDef net    fill:#f3e5f5,stroke:#8e24aa,stroke-width:3px,color:#4a148c
    linkStyle default stroke:#fb8c00,stroke-width:4px
```

---

## 📁 Project Structure

```
Encryption_test/
├── AESUtil.java                      # AES encrypt / decrypt helper (shared by both sides)
├── Chat_Server_Encrypt_Version.java  # Server window: listens on port 3000
└── Chat_Client_Encrypt_Version.java  # Client window: connects to localhost:3000
```

| File | Role |
|------|------|
| `AESUtil` | Static `encrypt(String)` and `decrypt(String)` methods using AES with a shared secret key. Output is Base64 text so it can be sent safely with `writeUTF`. |
| `Chat_Server_Encrypt_Version` | Swing GUI + `ServerSocket` on port **3000**. Waits for one client, then sends and receives messages. |
| `Chat_Client_Encrypt_Version` | Swing GUI + `Socket` to `localhost:3000`. Same send/receive logic as the server. |

---

## 🧭 System Architecture

Both programs are built the same way: **UI → Encryption → Socket**. They are mirror images of each other.

```mermaid
flowchart LR
    subgraph SERVER["🖥️  SERVER PROCESS"]
        direction LR
        SUI["🎨 Swing UI<br/>chat bubbles + input"]:::ui
        SAES["🔐 AESUtil<br/>encrypt / decrypt"]:::crypto
        SSOCK["🔌 ServerSocket :3000<br/>DataInput / OutputStream"]:::net
        SUI <--> SAES <--> SSOCK
    end

    subgraph CLIENT["💻  CLIENT PROCESS"]
        direction LR
        CSOCK["🔌 Socket to localhost:3000<br/>DataInput / OutputStream"]:::net
        CAES["🔐 AESUtil<br/>encrypt / decrypt"]:::crypto
        CUI["🎨 Swing UI<br/>chat bubbles + input"]:::ui
        CSOCK <--> CAES <--> CUI
    end

    SSOCK <==>|"🔒 Encrypted Base64 text over TCP"| CSOCK

    classDef ui     fill:#e0f7fa,stroke:#00acc1,stroke-width:2px,color:#006064
    classDef crypto fill:#fff3e0,stroke:#fb8c00,stroke-width:2px,color:#e65100
    classDef net    fill:#f3e5f5,stroke:#8e24aa,stroke-width:2px,color:#4a148c

    style SERVER fill:#e3f2fd,stroke:#1565c0,stroke-width:3px,stroke-dasharray: 6 4,color:#0d47a1
    style CLIENT fill:#e8f5e9,stroke:#2e7d32,stroke-width:3px,stroke-dasharray: 6 4,color:#1b5e20

    linkStyle 4 stroke:#8e24aa,stroke-width:5px
```

---

## ⚙️ How It Works

### 1. Connection setup

The server starts listening first. The client then connects, and both sides open streams and start a background listener.

```mermaid
sequenceDiagram
    autonumber
    participant S as 🖥️ Server
    participant C as 💻 Client

    rect rgba(30, 136, 229, 0.15)
        Note over S: 🟦 Server boots up
        S->>S: new ServerSocket(3000)
        S->>S: UI shows "Waiting for client..."
    end

    rect rgba(142, 36, 170, 0.15)
        Note over S,C: 🟪 Handshake
        C->>S: new Socket("localhost", 3000)
        S->>S: ss.accept() returns a Socket
    end

    rect rgba(67, 160, 71, 0.15)
        Note over S,C: 🟩 Ready to chat
        S->>S: UI shows "Client Connected!"
        S-->>C: Both open DataInputStream and DataOutputStream
        Note over S,C: Each side starts a background thread that listens for messages
    end
```

### 2. Sending a message (example: the user types "Hello")

```mermaid
sequenceDiagram
    autonumber
    actor U1 as 👩 User A
    participant A as 📤 Sender App
    participant N as 🌐 TCP Network
    participant B as 📥 Receiver App
    actor U2 as 👨 User B

    rect rgba(30, 136, 229, 0.15)
        Note over U1,A: 🟦 SENDER SIDE
        U1->>A: Types "Hello" and clicks Send
        A->>A: 🔐 AES encrypt text into bytes
        A->>A: 🔤 Base64 encode into "k3J9x...=="
        A-->>U1: Shows green bubble on the right
    end

    rect rgba(142, 36, 170, 0.15)
        Note over A,B: 🟪 IN TRANSIT (only cipher text is visible)
        A->>N: dos.writeUTF("k3J9x...==")
        N->>B: dis.readUTF() gives "k3J9x...=="
    end

    rect rgba(67, 160, 71, 0.15)
        Note over B,U2: 🟩 RECEIVER SIDE
        B->>B: 🔤 Base64 decode into bytes
        B->>B: 🔓 AES decrypt into "Hello"
        B-->>U2: Shows grey bubble on the left
    end
```

### 3. The encryption pipeline

```mermaid
flowchart LR
    subgraph SENDER["📤 SENDER"]
        direction LR
        P1["📝 Plain text<br/>Hello"]:::plain
        E1["🔐 AES encrypt<br/>128-bit key"]:::crypto
        B1["🔤 Base64<br/>encode"]:::crypto
        P1 -->|"getBytes UTF-8"| E1 --> B1
    end

    subgraph RECEIVER["📥 RECEIVER"]
        direction LR
        B2["🔤 Base64<br/>decode"]:::crypto
        D1["🔓 AES decrypt<br/>same key"]:::crypto
        P2["📝 Plain text<br/>Hello"]:::plain
        B2 --> D1 -->|"new String UTF-8"| P2
    end

    B1 ==>|"writeUTF"| CT["🔒 CIPHER TEXT<br/>k3J9x...=="]:::cipher
    CT ==>|"readUTF"| B2

    classDef plain  fill:#e8f5e9,stroke:#43a047,stroke-width:2px,color:#1b5e20
    classDef cipher fill:#ffebee,stroke:#e53935,stroke-width:3px,color:#b71c1c
    classDef crypto fill:#fff3e0,stroke:#fb8c00,stroke-width:2px,color:#e65100

    style SENDER   fill:#e3f2fd,stroke:#1565c0,stroke-width:2px,color:#0d47a1
    style RECEIVER fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px,color:#1b5e20
```

**Why Base64?** AES output is raw binary, which is not guaranteed to be valid text. Base64 turns it into plain ASCII so `writeUTF` and `readUTF` can carry it without corruption.

### 4. Threading model

Swing is single-threaded, so the work is split to keep the window responsive.

```mermaid
flowchart TB
    subgraph EDT["🎨 UI THREAD (Event Dispatch Thread)"]
        direction LR
        CLICK["🖱️ Send button<br/>clicked"]:::ui
        SEND["📤 sendMessage()<br/>encrypt + write"]:::crypto
        DRAW["💬 addMessage()<br/>draw chat bubble"]:::ui
        CLICK --> SEND
    end

    SOCK(("🌐<br/>Socket")):::net

    subgraph BG["🔄 BACKGROUND THREAD"]
        LOOP["👂 while true<br/>readUTF then decrypt"]:::crypto
    end

    SEND -->|"writeUTF"| SOCK
    SOCK -->|"readUTF"| LOOP
    LOOP -->|"SwingUtilities.invokeLater"| DRAW

    classDef ui     fill:#e0f7fa,stroke:#00acc1,stroke-width:2px,color:#006064
    classDef crypto fill:#fff3e0,stroke:#fb8c00,stroke-width:2px,color:#e65100
    classDef net    fill:#f3e5f5,stroke:#8e24aa,stroke-width:3px,color:#4a148c

    style EDT fill:#e1f5fe,stroke:#0277bd,stroke-width:3px,color:#01579b
    style BG  fill:#fff8e1,stroke:#f9a825,stroke-width:3px,color:#f57f17
```

- **Background thread**: blocks on `readUTF()` waiting for incoming data. Doing this on the UI thread would freeze the window.
- **`SwingUtilities.invokeLater`**: safely hands decrypted messages back to the UI thread so the bubble can be drawn.

### 5. What an eavesdropper sees

```mermaid
flowchart LR
    ALICE["👩 Alice types<br/>Meet at 5 PM"]:::plain
    ENC["🔐 Encrypt"]:::crypto
    NET["🌐 Network cable<br/>x7Qp2Lm9...=="]:::cipher
    DEC["🔓 Decrypt"]:::crypto
    BOB["👨 Bob reads<br/>Meet at 5 PM"]:::plain
    EVE["🕵️ Eavesdropper sees<br/>x7Qp2Lm9...==<br/>(gibberish)"]:::cipher

    ALICE ==> ENC ==> NET ==> DEC ==> BOB
    NET -.->|"sniffs traffic"| EVE

    classDef plain  fill:#e8f5e9,stroke:#43a047,stroke-width:2px,color:#1b5e20
    classDef cipher fill:#ffebee,stroke:#e53935,stroke-width:2px,color:#b71c1c
    classDef crypto fill:#fff3e0,stroke:#fb8c00,stroke-width:2px,color:#e65100

    linkStyle 0,1,2,3 stroke:#8e24aa,stroke-width:4px
    linkStyle 4 stroke:#e53935,stroke-width:3px,stroke-dasharray: 5 5
```

> ⚠️ This only holds as long as the key stays secret. In this project the key is hard-coded in the source, so anyone who has the code can decrypt (see Limitations below).

---

## 🎨 UI Overview

| Element | Description |
|---------|-------------|
| Chat panel | Vertical `BoxLayout` inside a `JScrollPane`; auto-scrolls to the newest message |
| Sent bubble | Green (`#005C4B`), aligned right |
| Received bubble | Dark grey (`#202C33`), aligned left |
| System messages | "Waiting for client...", "Client Connected!", "Connection Lost" shown as grey bubbles |
| Input bar | `JTextField` + green **Send** button at the bottom |
| Rounded bubbles | `JLabel.paintComponent` overridden to fill a `RoundRectangle2D` with anti-aliasing |

---

## 🚀 How to Run

**Requirements:** JDK 8 or newer.

```bash
cd Encryption_test

# 1. Compile everything
javac AESUtil.java Chat_Server_Encrypt_Version.java Chat_Client_Encrypt_Version.java

# 2. Start the SERVER first (terminal 1)
java Chat_Server_Encrypt_Version

# 3. Then start the CLIENT (terminal 2)
java Chat_Client_Encrypt_Version
```

Start order matters: the client tries to connect once at startup, so the server must already be listening.

### See the encryption in action
Each side prints to its terminal when you send a message:

```
PLAIN TEXT  : Hello
ENCRYPTED  : q8w3Zl0k9Yx1oT2mP5aVbg==
```

---

## ⚠️ Limitations & Security Notes

This is an educational project, not production-grade security.

| Issue | Why it matters | Better approach |
|-------|----------------|-----------------|
| **Hard-coded key** (`"1234567890123456"`) | Anyone with the source code can decrypt all traffic | Generate keys at runtime; exchange them with Diffie-Hellman / ECDH |
| **`Cipher.getInstance("AES")`** defaults to **AES/ECB/PKCS5Padding** | ECB encrypts identical blocks to identical ciphertext, leaking patterns | Use **AES/GCM/NoPadding** with a random IV per message |
| **No integrity / authentication** | Messages can be tampered with or replayed undetected | GCM mode (built-in authentication tag) |
| **Client connects to `localhost` only** | Cannot chat across machines without editing code | Take the host and port from a config file or input field |
| **One client only** | The server calls `accept()` once | Loop on `accept()` and spawn a thread per client |
| **Fixed bubble height (45px)** | Long messages may be clipped | Use wrapped text (e.g. HTML label or `JTextArea`) |

---

## 🛠️ Possible Improvements

- [ ] Switch to AES-GCM with a random IV (prepend IV to the ciphertext)
- [ ] Add a key-exchange handshake (ECDH) instead of a shared static key
- [ ] Make server host/port configurable
- [ ] Support multiple clients (group chat)
- [ ] Add timestamps and message status ticks
- [ ] Wrap TCP in TLS (`SSLSocket`) for transport-level security

---

## 📚 Concepts Demonstrated

- TCP socket programming (`ServerSocket`, `Socket`)
- Data streams (`DataInputStream.readUTF`, `DataOutputStream.writeUTF`)
- Symmetric encryption with the JCE (`javax.crypto.Cipher`, `SecretKeySpec`)
- Base64 encoding of binary data
- Swing GUI with custom painting and lambdas
- Multithreading with `Thread` and `SwingUtilities.invokeLater`