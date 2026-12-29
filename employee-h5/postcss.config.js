// 移动端适配：设计稿 375 宽，写 px 自动转 vw
export default {
  plugins: {
    'postcss-px-to-viewport-8-plugin': {
      unitToConvert: 'px',
      viewportWidth: 375,
      unitPrecision: 5,
      propList: ['*'],
      viewportUnit: 'vw',
      fontViewportUnit: 'vw',
      // .ignore- 与 .hairline 开头的类名不转换，方便做 1px 边框等特殊处理
      selectorBlackList: ['.ignore-', '.hairline'],
      minPixelValue: 1,
      mediaQuery: false,
      replace: true,
      landscape: false
    }
  }
}
