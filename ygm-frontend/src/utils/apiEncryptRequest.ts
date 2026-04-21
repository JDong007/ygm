import CryptoJS from 'crypto-js'
import JSEncrypt from 'jsencrypt'
import { ApiCrypto } from '@/constants/apiCrypto'
import { AppConfig } from '@/constants/config'

/** 与 Hutool `SecureUtil.aes` + `EncryptUtils.encryptByAes`（AES/ECB/PKCS5Padding + Base64 密文）对齐 */
function encryptAesBase64(plain: string, password: string): string {
  const key = CryptoJS.enc.Utf8.parse(password)
  const encrypted = CryptoJS.AES.encrypt(CryptoJS.enc.Utf8.parse(plain), key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7,
  })
  return encrypted.ciphertext.toString(CryptoJS.enc.Base64)
}

/** 与后端 `EncryptUtils.encryptByBase64`（UTF-8 再 Base64）一致 */
function utf8ToBase64(s: string): string {
  return CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(s))
}

function pemPublicKeyLines(b64: string): string {
  const lines = b64.match(/.{1,64}/g)?.join('\n') ?? b64
  return lines
}

function rsaEncryptWithBackendPublic(plainUtf8: string): string {
  const jse = new JSEncrypt()
  const pkcs8 = `-----BEGIN PUBLIC KEY-----\n${pemPublicKeyLines(ApiCrypto.backendPublicKey)}\n-----END PUBLIC KEY-----`
  jse.setPublicKey(pkcs8)
  let out = jse.encrypt(plainUtf8)
  if (!out) {
    const pkcs1 = `-----BEGIN RSA PUBLIC KEY-----\n${pemPublicKeyLines(ApiCrypto.backendPublicKey)}\n-----END RSA PUBLIC KEY-----`
    jse.setPublicKey(pkcs1)
    out = jse.encrypt(plainUtf8)
  }
  if (!out) throw new Error('RSA 加密失败，请检查后端公钥与 jsencrypt 兼容性')
  return out
}

function randomString32(): string {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
  let s = ''
  for (let i = 0; i < 32; i++) s += chars.charAt(Math.floor(Math.random() * chars.length))
  return s
}

export interface EncryptedHttpPayload {
  headers: Record<string, string>
  body: string
}

/**
 * 按 `CryptoFilter` + `DecryptRequestBodyWrapper` 约定打包请求。
 * 默认开启；仅 `VITE_API_ENCRYPT=false` 时发明文（与 Nacos `api-decrypt.enabled` 配套）。
 */
export function buildEncryptedRequestPayload(jsonBody: object): EncryptedHttpPayload {
  const aesPassword = randomString32()
  const aesKeyB64 = utf8ToBase64(aesPassword)
  const headerRsa = rsaEncryptWithBackendPublic(aesKeyB64)
  const bodyStr = JSON.stringify(jsonBody)
  const encryptedBody = encryptAesBase64(bodyStr, aesPassword)
  return {
    headers: {
      'Content-Type': 'application/json',
      [ApiCrypto.headerFlag]: headerRsa,
    },
    body: encryptedBody,
  }
}

export function buildAuthRequestPayload(jsonBody: object): EncryptedHttpPayload {
  if (!AppConfig.apiEncrypt) {
    return {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(jsonBody),
    }
  }
  return buildEncryptedRequestPayload(jsonBody)
}
