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

<img width="2586" height="510" alt="image" src="https://github.com/user-attachments/assets/6c241bd1-561f-48d0-838b-304c93d4e76e" />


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

<img width="2679" height="1581" alt="image" src="https://github.com/user-attachments/assets/0799dc90-1a06-4112-a10a-3d7eda02d973" />


## ⚙️ How It Works

### 1. Connection setup

The server starts listening first. The client then connects, and both sides open streams and start a background listener.

<img width="2409" height="2961" alt="image" src="https://github.com/user-attachments/assets/299d148d-3490-4fbe-acf6-51d1bf009fc7" />


### 2. Sending a message (example: the user types "Hello")

<img width="3510" height="3150" alt="image" src="https://github.com/user-attachments/assets/92eec9c9-ab31-4850-86d4-fab2dbae0560" />


### 3. The encryption pipeline

<img width="3042" height="1581" alt="image" src="https://github.com/user-attachments/assets/567884d0-3742-47eb-a78c-971c3d1dc200" />


**Why Base64?** AES output is raw binary, which is not guaranteed to be valid text. Base64 turns it into plain ASCII so `writeUTF` and `readUTF` can carry it without corruption.

### 4. Threading model

Swing is single-threaded, so the work is split to keep the window responsive.

<img width="1950" height="2448" alt="image" src="https://github.com/user-attachments/assets/b4354f04-a3ad-4e69-b3d8-7356bea11fcf" />


- **Background thread**: blocks on `readUTF()` waiting for incoming data. Doing this on the UI thread would freeze the window.
- **`SwingUtilities.invokeLater`**: safely hands decrypted messages back to the UI thread so the bubble can be drawn.

### 5. What an eavesdropper sees

<img width="2673" height="894" alt="image" src="https://github.com/user-attachments/assets/f91c08ef-baf6-48f8-8058-01032283af50" />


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
