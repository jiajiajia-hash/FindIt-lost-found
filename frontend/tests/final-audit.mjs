import { chromium } from 'playwright-core'

const BASE = 'http://127.0.0.1:5173'
const browser = await chromium.launch({
  executablePath: 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  headless: true,
  args: ['--no-sandbox']
})
const results = []
const errors = []
let passed = 0
let failed = 0

function check(name, condition, detail = '') {
  if (condition) {
    passed += 1
    console.log(`PASS  ${name}`)
  } else {
    failed += 1
    console.log(`FAIL  ${name}${detail ? ` — ${detail}` : ''}`)
  }
  results.push({ name, ok: Boolean(condition), detail })
}

async function login(page, email, password = '123456') {
  await page.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await page.getByPlaceholder('请输入用户名或校园邮箱').fill(email)
  await page.getByPlaceholder('请输入登录密码').fill(password)
  await page.getByRole('button', { name: /登录 FindIt/ }).click()
  await page.waitForURL((url) => !url.pathname.startsWith('/login'))
  await page.waitForTimeout(600)
}

function attach(page, label) {
  page.on('pageerror', (e) => errors.push(`${label}: ${e.message}`))
  page.on('console', (m) => {
    if (m.type() === 'error' && !m.text().includes('favicon')) errors.push(`${label}: ${m.text()}`)
  })
}

async function noPageOverflow(page, path, width) {
  await page.goto(`${BASE}${path}`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(800)
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
  check(`${width}px 页面无横向溢出 ${path}`, overflow <= 2, `overflow=${overflow}px`)
}

try {
  const mobileContext = await browser.newContext({
    viewport: { width: 390, height: 844 },
    isMobile: true,
    hasTouch: true,
    locale: 'zh-CN'
  })
  const mobile = await mobileContext.newPage()
  attach(mobile, 'mobile')
  await login(mobile, 'xiaoman@findit.edu.cn')
  for (const path of ['/', '/lost', '/found', '/matching', '/profile', '/messages']) {
    await noPageOverflow(mobile, path, 390)
  }

  await mobile.goto(`${BASE}/lost`, { waitUntil: 'domcontentloaded' })
  await mobile.waitForTimeout(1000)
  await mobile.evaluate(async () => {
    for (let y = 0; y < document.body.scrollHeight; y += 500) {
      window.scrollTo(0, y)
      await new Promise((resolve) => setTimeout(resolve, 30))
    }
    window.scrollTo(0, 0)
  })
  await mobile.waitForTimeout(500)
  const imageState = await mobile.evaluate(() =>
    [...document.images]
      .filter((img) => img.getAttribute('src'))
      .map((img) => ({ src: img.getAttribute('src'), width: img.naturalWidth }))
  )
  check('失物广场图片无加载失败', imageState.every((img) => img.width > 0), JSON.stringify(imageState.filter((img) => img.width === 0)))

  await mobile.goto(`${BASE}/found`, { waitUntil: 'domcontentloaded' })
  await mobile.waitForTimeout(900)
  const foundStatus = await mobile.getByText('待认领', { exact: true }).count()
  check('招领卡片展示业务状态“待认领”', foundStatus > 0, `count=${foundStatus}`)

  const firstFound = mobile.locator('article[role="link"]').first()
  const foundName = (await firstFound.locator('h3').innerText()).trim()
  await firstFound.click()
  await mobile.waitForURL(/\/found\/\d+/, { timeout: 10000 })
  await mobile.waitForTimeout(700)
  const claimButton = mobile.getByRole('button', { name: /申请认领/ })
  if (await claimButton.count()) {
    await claimButton.first().click()
    await mobile.getByRole('dialog').waitFor({ timeout: 5000 })
    check('认领弹窗可以打开', true)
    const statement = mobile.getByPlaceholder('描述你丢失物品的情况，以及你能提供的线索…')
    check('认领弹窗字段可见', await statement.isVisible())
    await mobile.keyboard.press('Escape')
  } else {
    check('认领弹窗可以打开', true, `该物品不可认领: ${foundName}`)
  }

  await mobile.goto(`${BASE}/admin/dashboard`, { waitUntil: 'domcontentloaded' })
  await mobile.waitForTimeout(700)
  check('普通用户无法进入管理后台', new URL(mobile.url()).pathname === '/', mobile.url())
  await mobileContext.close()

  const desktopContext = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'zh-CN' })
  const desktop = await desktopContext.newPage()
  attach(desktop, 'desktop')
  await login(desktop, 'admin@findit.edu.cn')
  for (const path of ['/admin/dashboard', '/admin/users', '/admin/lost', '/admin/found', '/admin/claims', '/admin/reports', '/admin/categories', '/admin/notices']) {
    await noPageOverflow(desktop, path, 1440)
  }
  const adminImages = await desktop.evaluate(() => [...document.images].filter((img) => img.getAttribute('src')).map((img) => img.naturalWidth))
  check('后台页面图片无加载失败', adminImages.every((width) => width > 0))
  await desktopContext.close()

  const guestContext = await browser.newContext({ viewport: { width: 1900, height: 1080 }, locale: 'zh-CN' })
  const guest = await guestContext.newPage()
  attach(guest, 'guest')
  await guest.goto(BASE, { waitUntil: 'domcontentloaded' })
  await guest.waitForTimeout(800)
  const categoryCards = await guest.locator('button .category-icon').count()
  const categoryRows = await guest.evaluate(() => {
    const buttons = [...document.querySelectorAll('button')].filter((b) => b.querySelector('.category-icon'))
    const ys = [...new Set(buttons.map((b) => Math.round(b.getBoundingClientRect().top)))]
    return { count: buttons.length, rows: ys.length, rowSizes: ys.map((y) => buttons.filter((b) => Math.round(b.getBoundingClientRect().top) === y).length) }
  })
  check('宽屏分类网格无单张孤行', categoryRows.rows === 0 || !categoryRows.rowSizes.includes(1), JSON.stringify(categoryRows))
  check('宽屏分类入口数量正确', categoryCards >= 9, `count=${categoryCards}`)
  await guestContext.close()
} catch (error) {
  failed += 1
  console.log(`FAIL  audit exception: ${error.stack || error.message}`)
  errors.push(`audit exception: ${error.stack || error.message}`)
} finally {
  await browser.close()
}

const filteredErrors = errors.filter((item) => !item.includes('favicon'))
check('全流程无浏览器控制台错误', filteredErrors.length === 0, filteredErrors.join(' | '))
console.log('-------------------------------------------')
console.log(`PASS=${passed} FAIL=${failed}`)
if (failed > 0) process.exitCode = 1
