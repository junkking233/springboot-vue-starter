"""Pure-Python standard-library AES-256-GCM helper for scaffold password encryption.

Produces and verifies the exact same `aes256gcm:<b64(12B iv)>:<b64(ct+16B tag)>`
format as the Java backend's `PasswordUtils` (AES/GCM/NoPadding, 256-bit key,
96-bit IV, 128-bit authentication tag) without external pip dependencies.
"""

from __future__ import annotations

import base64
import hmac
import secrets

PREFIX = "aes256gcm:"
KEY_BYTES = 32
IV_BYTES = 12
TAG_BYTES = 16

_SBOX = (
    0x63, 0x7C, 0x77, 0x7B, 0xF2, 0x6B, 0x6F, 0xC5, 0x30, 0x01, 0x67, 0x2B, 0xFE, 0xD7, 0xAB, 0x76,
    0xCA, 0x82, 0xC9, 0x7D, 0xFA, 0x59, 0x47, 0xF0, 0xAD, 0xD4, 0xA2, 0xAF, 0x9C, 0xA4, 0x72, 0xC0,
    0xB7, 0xFD, 0x93, 0x26, 0x36, 0x3F, 0xF7, 0xCC, 0x34, 0xA5, 0xE5, 0xF1, 0x71, 0xD8, 0x31, 0x15,
    0x04, 0xC7, 0x23, 0xC3, 0x18, 0x96, 0x05, 0x9A, 0x07, 0x12, 0x80, 0xE2, 0xEB, 0x27, 0xB2, 0x75,
    0x09, 0x83, 0x2C, 0x1A, 0x1B, 0x6E, 0x5A, 0xA0, 0x52, 0x3B, 0xD6, 0xB3, 0x29, 0xE3, 0x2F, 0x84,
    0x53, 0xD1, 0x00, 0xED, 0x20, 0xFC, 0xB1, 0x5B, 0x6A, 0xCB, 0xBE, 0x39, 0x4A, 0x4C, 0x58, 0xCF,
    0xD0, 0xEF, 0xAA, 0xFB, 0x43, 0x4D, 0x33, 0x85, 0x45, 0xF9, 0x02, 0x7F, 0x50, 0x3C, 0x9F, 0xA8,
    0x51, 0xA3, 0x40, 0x8F, 0x92, 0x9D, 0x38, 0xF5, 0xBC, 0xB6, 0xDA, 0x21, 0x10, 0xFF, 0xF3, 0xD2,
    0xCD, 0x0C, 0x13, 0xEC, 0x5F, 0x97, 0x44, 0x17, 0xC4, 0xA7, 0x7E, 0x3D, 0x64, 0x5D, 0x19, 0x73,
    0x60, 0x81, 0x4F, 0xDC, 0x22, 0x2A, 0x90, 0x88, 0x46, 0xEE, 0xB8, 0x14, 0xDE, 0x5E, 0x0B, 0xDB,
    0xE0, 0x32, 0x3A, 0x0A, 0x49, 0x06, 0x24, 0x5C, 0xC2, 0xD3, 0xAC, 0x62, 0x91, 0x95, 0xE4, 0x79,
    0xE7, 0xC8, 0x37, 0x6D, 0x8D, 0xD5, 0x4E, 0xA9, 0x6C, 0x56, 0xF4, 0xEA, 0x65, 0x7A, 0xAE, 0x08,
    0xBA, 0x78, 0x25, 0x2E, 0x1C, 0xA6, 0xB4, 0xC6, 0xE8, 0xDD, 0x74, 0x1F, 0x4B, 0xBD, 0x8B, 0x8A,
    0x70, 0x3E, 0xB5, 0x66, 0x48, 0x03, 0xF6, 0x0E, 0x61, 0x35, 0x57, 0xB9, 0x86, 0xC1, 0x1D, 0x9E,
    0xE1, 0xF8, 0x98, 0x11, 0x69, 0xD9, 0x8E, 0x94, 0x9B, 0x1E, 0x87, 0xE9, 0xCE, 0x55, 0x28, 0xDF,
    0x8C, 0xA1, 0x89, 0x0D, 0xBF, 0xE6, 0x42, 0x68, 0x41, 0x99, 0x2D, 0x0F, 0xB0, 0x54, 0xBB, 0x16,
)
_RCON = (0x00, 0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40)


def _xtime(a: int) -> int:
    return ((a << 1) ^ 0x1B) & 0xFF if a & 0x80 else (a << 1) & 0xFF


def _expand_key_256(key: bytes) -> list[bytes]:
    if len(key) != KEY_BYTES:
        raise ValueError("AES-256 key must be exactly 32 bytes")
    words = [list(key[i : i + 4]) for i in range(0, 32, 4)]
    for i in range(8, 60):
        temp = words[i - 1][:]
        if i % 8 == 0:
            temp = [_SBOX[temp[1]] ^ _RCON[i // 8], _SBOX[temp[2]], _SBOX[temp[3]], _SBOX[temp[0]]]
        elif i % 8 == 4:
            temp = [_SBOX[b] for b in temp]
        prev = words[i - 8]
        words.append([prev[j] ^ temp[j] for j in range(4)])
    return [bytes(b for w in words[r * 4 : (r + 1) * 4] for b in w) for r in range(15)]


def _aes256_encrypt_block(round_keys: list[bytes], block: bytes) -> bytes:
    s = [block[i] ^ round_keys[0][i] for i in range(16)]
    for r in range(1, 15):
        s = [_SBOX[b] for b in s]
        # ShiftRows (column-major state)
        s = [
            s[0], s[5], s[10], s[15],
            s[4], s[9], s[14], s[3],
            s[8], s[13], s[2], s[7],
            s[12], s[1], s[6], s[11],
        ]
        if r < 14:
            # MixColumns
            for c in range(0, 16, 4):
                a0, a1, a2, a3 = s[c], s[c + 1], s[c + 2], s[c + 3]
                t = a0 ^ a1 ^ a2 ^ a3
                s[c] = a0 ^ t ^ _xtime(a0 ^ a1)
                s[c + 1] = a1 ^ t ^ _xtime(a1 ^ a2)
                s[c + 2] = a2 ^ t ^ _xtime(a2 ^ a3)
                s[c + 3] = a3 ^ t ^ _xtime(a3 ^ a0)
        rk = round_keys[r]
        s = [s[i] ^ rk[i] for i in range(16)]
    return bytes(s)


def _gf_mul(x: int, y: int) -> int:
    z = 0
    v = y
    for i in range(127, -1, -1):
        if (x >> i) & 1:
            z ^= v
        if v & 1:
            v = (v >> 1) ^ (0xE1 << 120)
        else:
            v >>= 1
    return z


def _ghash(h_int: int, aad: bytes, ciphertext: bytes) -> bytes:
    y = 0
    for data in (aad, ciphertext):
        for offset in range(0, len(data), 16):
            chunk = data[offset : offset + 16]
            if len(chunk) < 16:
                chunk = chunk + b"\x00" * (16 - len(chunk))
            y = _gf_mul(y ^ int.from_bytes(chunk, "big"), h_int)
    lengths = (len(aad) * 8).to_bytes(8, "big") + (len(ciphertext) * 8).to_bytes(8, "big")
    y = _gf_mul(y ^ int.from_bytes(lengths, "big"), h_int)
    return y.to_bytes(16, "big")


def _inc32(counter_block: bytes) -> bytes:
    ctr = (int.from_bytes(counter_block[12:], "big") + 1) & 0xFFFFFFFF
    return counter_block[:12] + ctr.to_bytes(4, "big")


def _gctr(round_keys: list[bytes], icb: bytes, data: bytes) -> bytes:
    if not data:
        return b""
    out = bytearray()
    cb = icb
    for offset in range(0, len(data), 16):
        ks = _aes256_encrypt_block(round_keys, cb)
        chunk = data[offset : offset + 16]
        out.extend(a ^ b for a, b in zip(chunk, ks))
        cb = _inc32(cb)
    return bytes(out)


def aes256_gcm_encrypt(key: bytes, iv: bytes, plaintext: bytes, aad: bytes = b"") -> tuple[bytes, bytes]:
    if len(iv) != IV_BYTES:
        raise ValueError("GCM IV must be 12 bytes")
    rks = _expand_key_256(key)
    h_int = int.from_bytes(_aes256_encrypt_block(rks, b"\x00" * 16), "big")
    j0 = iv + b"\x00\x00\x00\x01"
    ciphertext = _gctr(rks, _inc32(j0), plaintext)
    s = _ghash(h_int, aad, ciphertext)
    tag = _gctr(rks, j0, s)
    return ciphertext, tag


def aes256_gcm_decrypt(key: bytes, iv: bytes, ciphertext: bytes, tag: bytes, aad: bytes = b"") -> bytes:
    if len(iv) != IV_BYTES or len(tag) != TAG_BYTES:
        raise ValueError("Invalid IV or tag length")
    rks = _expand_key_256(key)
    h_int = int.from_bytes(_aes256_encrypt_block(rks, b"\x00" * 16), "big")
    j0 = iv + b"\x00\x00\x00\x01"
    expected_tag = _gctr(rks, j0, _ghash(h_int, aad, ciphertext))
    if not hmac.compare_digest(expected_tag, tag):
        raise ValueError("AES-GCM authentication tag mismatch")
    return _gctr(rks, _inc32(j0), ciphertext)


def generate_key_b64() -> str:
    return base64.b64encode(secrets.token_bytes(KEY_BYTES)).decode("ascii")


def decode_key_b64(key_b64: str) -> bytes:
    if not key_b64 or not key_b64.strip():
        raise ValueError("PASSWORD_AES_KEY 不能为空")
    try:
        key = base64.b64decode(key_b64.strip(), validate=True)
    except Exception as exc:
        raise ValueError("PASSWORD_AES_KEY 必须是合法 Base64 字符串") from exc
    if len(key) != KEY_BYTES:
        raise ValueError("PASSWORD_AES_KEY 解码后必须正好为 32 字节（256 位）")
    return key


def encrypt_password(raw_password: str, key_b64: str, iv: bytes | None = None) -> str:
    key = decode_key_b64(key_b64)
    nonce = secrets.token_bytes(IV_BYTES) if iv is None else iv
    ciphertext, tag = aes256_gcm_encrypt(key, nonce, raw_password.encode("utf-8"))
    return (
        PREFIX
        + base64.b64encode(nonce).decode("ascii")
        + ":"
        + base64.b64encode(ciphertext + tag).decode("ascii")
    )


def decrypt_password(stored: str, key_b64: str) -> str:
    if not stored.startswith(PREFIX):
        raise ValueError("密文缺少 aes256gcm: 前缀")
    parts = stored[len(PREFIX) :].split(":")
    if len(parts) != 2:
        raise ValueError("密文格式错误")
    key = decode_key_b64(key_b64)
    iv = base64.b64decode(parts[0], validate=True)
    payload = base64.b64decode(parts[1], validate=True)
    if len(payload) < TAG_BYTES:
        raise ValueError("密文长度不足")
    plaintext = aes256_gcm_decrypt(key, iv, payload[:-TAG_BYTES], payload[-TAG_BYTES:])
    return plaintext.decode("utf-8")
