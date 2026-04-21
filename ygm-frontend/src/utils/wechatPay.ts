/**
 * 微信小程序调起支付（参数与支付服务 `wechatPayParams` 一致）。
 */
export async function requestWechatMiniProgramPay(params: Record<string, string>): Promise<void> {
  const timeStamp = params.timeStamp
  const nonceStr = params.nonceStr
  const pkg = params.package
  const signType = params.signType
  const paySign = params.paySign
  if (!timeStamp || !nonceStr || !pkg || !signType || !paySign) {
    throw new Error('支付参数不完整')
  }
  await new Promise<void>((resolve, reject) => {
    // #ifdef MP-WEIXIN
    uni.requestPayment({
      provider: 'wxpay',
      timeStamp,
      nonceStr,
      package: pkg,
      signType,
      paySign,
      success: () => resolve(),
      fail: (err) => {
        const msg =
          err && typeof err === 'object' && 'errMsg' in err && typeof (err as { errMsg?: string }).errMsg === 'string'
            ? (err as { errMsg: string }).errMsg
            : '支付未完成'
        reject(new Error(msg))
      },
    })
    // #endif
    // #ifndef MP-WEIXIN
    reject(new Error('请在微信小程序内完成支付'))
    // #endif
  })
}
