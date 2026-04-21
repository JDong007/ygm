/**
 * 与后端 `api-decrypt`（Nacos application-common.yml）配套的 RSA 密钥。
 * 请求：用 backendPublicKey 加密 AES 密钥写入 headerFlag；后端用后端私钥解密。
 * 响应：后端用前端公钥加密 AES 密钥写入 headerFlag；用 frontendPrivateKey 解密后再 AES 解 body。
 * 生产环境建议改为构建注入或安全存储，勿将私钥提交到公开仓库。
 */
export const ApiCrypto = {
  /** 与后端 api-decrypt.headerFlag 一致 */
  headerFlag: 'encrypt-key',
  /** 后端公钥：加密发往服务器的 AES 密钥 */
  backendPublicKey:
    'MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCzG5xCuUvz06XEG2x9UTbWdabSKS7DSSGxMzCD9R1Dm5vWEvvojJXBy3BgBsHiEcQa5ILExzk6zQXqweseFaaYmWcxDE5GKTXCiizBBYTSPAnNQx9975iYQ5PFI1gEz351JNFNFLNF+c1LxxyTtnYSrsBXeY9k4fccpZtKhj+KLwIDAQAB',
  /** 前端私钥：解密响应头中的 AES 密钥（与后端 publicKey 为一对） */
  frontendPrivateKey:
    'MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAI2Uc9NgwvY/s4fodTfKxzbmKf/lTRZKPRZq8bLjpnfNcMnFWDbNQarMZpJwb7IQVNoyrwShsGITtN3NfCmEDDcWTaH7qr2HJyMx6o3LGgKpod6+nLH1w40BSlV1DWSXNs/cpLBHqSotpTFSpuK2wABaJMoyS34qiBekl75LAGtnAgMBAAECgYAobLlPowK33gNsbF6/wen0zm4yjy3eDe94TavaeK7I6UNpkSv5Zcz4sCkfafQygwA/VxZq+6HJtze+1xO7JOV5jm9VsRx0j4LcDkmZ1MnBKp3eeZyejUaLsC16cYt+pqvJdGSDJcQ/miIqFDfgzSsbOS5pgnxShs3LhedvkF/tSQJBAL//VMn0qBdWSaOtoZh8m5EA7eiFaledf5vR0OhNrDkd+ttVMpueytsJ85yTMm6C+R+XHcXE4jUHHNYB7NCHM7kCQQC8xpgag318WvLc5ls+1J5eM4x2F5sZS0jrAzmEiNSfbhTieYR3r5iM9vCaAvTzqKReOxZgHqZCQwWv7ydVjmgfAkAGXnPzlxgUXhpnQZVAt7F5Z+x8cCCM836OLrGdYyY5ZtMxf2wEWYolJflc0k0z+UhGUf781oEifS/psXqnmDSRAkAgforWHYYvLrSZY6mXMiAklPj7puqSuwvNMFvpPWhkHR3JMiOkOnym3ybhS9sASioo8kDSwNPbmg/TjfYWWxH/AkBO43Il4QecxgXw8gYyn8NJT5yQrhSu71bZS8ZRzt5X6eFVytGS7mAwlo7U9gpjaRqzt/nl1uTpxD6HCVUb0dY3',
} as const
