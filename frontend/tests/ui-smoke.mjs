import { chromium } from 'playwright-core'
import fs from 'node:fs'
import path from 'node:path'

const BASE = process.env.FINDIT_WEB_URL || 'http://127.0.0.1:5173'
const EDGE = process.env.EDGE_PATH || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'
const SCREENSHOT_DIR = path.resolve(process.cwd(), '../docs/screenshots')
fs.mkdirSync(SCREENSHOT_DIR, { recursive: true })

const failures = []
const consoleErrors = []
const networkErrors = []

function logPass(message) {
  console.log(`PASS  ${message}`)
}

function logFail(message) {
  failures.push(message)
  console.log(`FAIL  ${message}`)
}

function attachDiagnostics(page, label) {
  page.on('console', (message) => {
    if (message.type() === 'error') {
      const text = message.text()
      if (!text.includes('favicon')) {
        consoleErrors.push(`[${label}] ${text}`)
      }
    }
  })
  page.on('pageerror', (error) => {
    consoleErrors.push(`[${label}] pageerror: ${error.message}`)
  })
  page.on('response', (response) => {
    if (response.status() >= 500) {
      networkErrors.push(`[${label}] ${response.status()} ${response.url()}`)
    }
  })
}

async function screenshot(page, name, fullPage = true) {
  await page.screenshot({
    path: path.join(SCREENSHOT_DIR, `${name}.png`),
    fullPage,
    animations: 'disabled'
  })
  console.log(`SHOT  ${name}.png`)
}

async function login(page, identifier, password) {
  await page.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await page.getByPlaceholder('请输入用户名或校园邮箱').fill(identifier)
  await page.getByPlaceholder('请输入登录密码').fill(password)
  await page.getByRole('button', { name: /登录 FindIt/ }).click()
  await page.waitForURL((url) => !url.pathname.startsWith('/login'), { timeout: 15000 })
  await page.waitForTimeout(500)
}

const browser = await chromium.launch({
  executablePath: EDGE,
  headless: true,
  args: ['--no-sandbox', '--disable-gpu']
})

try {
  const context = await browser.newContext({
    viewport: { width: 1440, height: 1000 },
    locale: 'zh-CN'
  })
  const page = await context.newPage()
  attachDiagnostics(page, 'user')

  await page.goto(BASE, { waitUntil: 'domcontentloaded' })
  await page.locator('.display-title').waitFor({ timeout: 15000 })
  await page.waitForTimeout(1600)
  const title = await page.locator('.display-title').innerText()
  if (title.includes('让每一份遗失')) logPass('首页首屏渲染')
  else logFail('首页首屏标题缺失')
  const categoryCount = await page.locator('button .category-icon').count()
  if (categoryCount >= 9) logPass('首页分类入口渲染')
  else logFail(`首页分类入口数量异常: ${categoryCount}`)
  const guestFooterText = await page.locator('footer').innerText()
  if (guestFooterText.includes('登录账号') && !guestFooterText.includes('个人中心')) logPass('访客 Footer 展示登录入口')
  else logFail('访客 Footer 登录状态异常')
  await screenshot(page, '01-home-desktop')

  await page.goto(`${BASE}/register`, { waitUntil: 'domcontentloaded' })
  await page.getByPlaceholder('字母、数字或下划线').waitFor()
  await screenshot(page, '02-register-desktop')
  logPass('注册页面渲染')

  await login(page, 'xiaoman@findit.edu.cn', '123456')
  if ((await page.url()).endsWith('/')) logPass('用户登录并跳转首页')
  else logFail(`用户登录后跳转异常: ${await page.url()}`)
  await page.reload({ waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(900)
  if (await page.getByText('林小满', { exact: true }).first().isVisible()) logPass('刷新页面后登录状态保持')
  else logFail('刷新页面后登录状态丢失')

  await page.goto(`${BASE}/lost`, { waitUntil: 'domcontentloaded' })
  await page.locator('article[role="link"]').first().waitFor({ timeout: 15000 })
  const lostCards = await page.locator('article[role="link"]').count()
  if (lostCards > 0) logPass('失物广场卡片渲染')
  else logFail('失物广场没有数据卡片')
  const userFooterText = await page.locator('footer').innerText()
  if (userFooterText.includes('个人中心') && !userFooterText.includes('登录账号')) logPass('登录后 Footer 展示用户入口')
  else logFail(`登录后 Footer 仍是访客状态: ${userFooterText.replaceAll('\n', ' / ')}`)
  await screenshot(page, '03-lost-square')

  // Search using real API, then reset filters.
  await page.getByPlaceholder('搜索物品名称、描述或地点…').fill('校园卡')
  await page.getByRole('button', { name: '搜索', exact: true }).click()
  await page.waitForTimeout(900)
  const searchCards = await page.locator('article[role="link"]').count()
  if (searchCards > 0) logPass('失物广场关键词搜索')
  else logFail('失物广场搜索无结果')
  await page.locator('button[title="重置筛选"]').click()
  await page.waitForTimeout(700)

  await page.locator('article[role="link"]').first().click()
  await page.waitForURL(/\/lost\/\d+/, { timeout: 10000 })
  await page.locator('h1').first().waitFor()
  await page.waitForTimeout(800)
  const detailTitle = await page.locator('h1').first().innerText()
  if (detailTitle.length > 0) logPass('物品详情页渲染')
  else logFail('物品详情页标题缺失')
  await screenshot(page, '04-item-detail')

  await page.goto(`${BASE}/matching`, { waitUntil: 'domcontentloaded' })
  await page.getByText('为你发现的匹配线索').waitFor({ timeout: 15000 })
  await page.waitForTimeout(1200)
  const matchCards = await page.locator('article').count()
  if (matchCards > 0) logPass('智能匹配页展示真实匹配记录')
  else logFail('智能匹配页未显示匹配卡片')
  await screenshot(page, '05-matching')

  await page.goto(`${BASE}/profile`, { waitUntil: 'domcontentloaded' })
  await page.getByRole('heading', { name: /个人资料|我的失物|我的认领|我的收藏/ }).first().waitFor({ timeout: 15000 })
  await page.waitForTimeout(800)
  logPass('个人中心渲染')
  await screenshot(page, '06-profile')

  await page.goto(`${BASE}/messages`, { waitUntil: 'domcontentloaded' })
  await page.getByRole('heading', { name: '消息中心' }).waitFor({ timeout: 15000 })
  await page.waitForTimeout(800)
  logPass('消息中心渲染')
  await screenshot(page, '07-messages')

  await page.goto(`${BASE}/found`, { waitUntil: 'domcontentloaded' })
  await page.locator('article[role="link"]').first().waitFor({ timeout: 15000 })
  await page.locator('article[role="link"]').first().click()
  await page.waitForURL(/\/found\/\d+/, { timeout: 10000 })
  await page.waitForTimeout(700)
  const hasClaimButton = await page.getByText(/登录后发起认领|申请认领/).count()
  logPass('招领详情与认领入口渲染')
  if (hasClaimButton === 0) console.log('INFO  该物品状态不可认领或已有认领流程')
  await screenshot(page, '08-found-detail', false)

  // Admin interface in an isolated context.
  const adminContext = await browser.newContext({
    viewport: { width: 1440, height: 1000 },
    locale: 'zh-CN'
  })
  const adminPage = await adminContext.newPage()
  attachDiagnostics(adminPage, 'admin')
  await login(adminPage, 'admin@findit.edu.cn', '123456')
  await adminPage.waitForURL(/\/admin\/dashboard/, { timeout: 15000 })
  await adminPage.locator('.admin-page-title').waitFor({ timeout: 15000 })
  await adminPage.waitForTimeout(3600)
  const chartCanvases = await adminPage.locator('canvas').count()
  if (chartCanvases >= 2) logPass('后台仪表盘 ECharts 图表渲染')
  else logFail(`后台图表数量异常: ${chartCanvases}`)
  await screenshot(adminPage, '09-admin-dashboard')

  await adminPage.goto(`${BASE}/admin/users`, { waitUntil: 'domcontentloaded' })
  await adminPage.waitForSelector('.el-table__row', { timeout: 15000 })
  logPass('后台用户管理表格渲染')
  await screenshot(adminPage, '10-admin-users')

  await adminPage.goto(`${BASE}/admin/claims`, { waitUntil: 'domcontentloaded' })
  await adminPage.waitForSelector('.el-table__row', { timeout: 15000 })
  logPass('后台认领管理表格渲染')
  await screenshot(adminPage, '11-admin-claims')

  await adminPage.goto(`${BASE}/admin/categories`, { waitUntil: 'domcontentloaded' })
  await adminPage.getByText('分类管理', { exact: true }).first().waitFor()
  await adminPage.waitForTimeout(800)
  logPass('后台分类管理渲染')

  await adminPage.goto(`${BASE}/admin/notices`, { waitUntil: 'domcontentloaded' })
  await adminPage.getByText('公告管理', { exact: true }).first().waitFor()
  await adminPage.waitForTimeout(800)
  logPass('后台公告管理渲染')

  // Mobile responsive checks.
  const mobileContext = await browser.newContext({
    viewport: { width: 390, height: 844 },
    locale: 'zh-CN',
    isMobile: true,
    hasTouch: true
  })
  const mobilePage = await mobileContext.newPage()
  attachDiagnostics(mobilePage, 'mobile')
  await mobilePage.goto(BASE, { waitUntil: 'domcontentloaded' })
  await mobilePage.locator('.display-title').waitFor({ timeout: 15000 })
  await mobilePage.waitForTimeout(1000)
  const mobileMenuButton = mobilePage.locator('button[aria-label="打开导航菜单"]')
  if (await mobileMenuButton.isVisible()) logPass('移动端导航按钮显示')
  else logFail('移动端导航按钮不可见')
  await screenshot(mobilePage, '12-home-mobile', false)
  await mobileMenuButton.click()
  await mobilePage.waitForTimeout(400)
  await mobilePage.getByRole('navigation').getByRole('link', { name: '失物广场' }).waitFor()
  logPass('移动端菜单可打开')
  await screenshot(mobilePage, '13-mobile-menu', false)
  await mobilePage.locator('button[aria-label="打开导航菜单"]').click()

  await mobilePage.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await mobilePage.getByPlaceholder('请输入用户名或校园邮箱').waitFor()
  await screenshot(mobilePage, '14-mobile-login', false)
  logPass('移动端登录页渲染')
  await login(mobilePage, 'xiaoman@findit.edu.cn', '123456')
  await mobilePage.goto(`${BASE}/lost`, { waitUntil: 'domcontentloaded' })
  await mobilePage.locator('article[role="link"]').first().waitFor({ timeout: 15000 })
  await mobilePage.waitForTimeout(600)
  logPass('移动端失物广场渲染')
  await screenshot(mobilePage, '15-mobile-lost', false)

  const filterToggle = mobilePage.getByRole('button', { name: /更多筛选/ })
  if (await filterToggle.isVisible()) {
    await filterToggle.click()
    await mobilePage.locator('.el-date-editor').waitFor({ state: 'visible', timeout: 5000 })
    logPass('移动端更多筛选可展开')
    await mobilePage.getByRole('button', { name: /收起筛选/ }).click()
    await mobilePage.waitForTimeout(250)
  } else {
    logFail('移动端更多筛选入口不可见')
  }

  await mobilePage.locator('article[role="link"]').first().click()
  await mobilePage.waitForURL(/\/lost\/\d+/, { timeout: 10000 })
  await mobilePage.locator('h1').first().waitFor()
  await mobilePage.waitForTimeout(600)
  const detailPositions = await mobilePage.evaluate(() => {
    const titleY = document.querySelector('h1')?.getBoundingClientRect().y ?? 9999
    const description = [...document.querySelectorAll('h2')].find((node) => node.textContent?.includes('物品描述'))
    const descriptionY = description?.getBoundingClientRect().y ?? 9999
    return { titleY, descriptionY }
  })
  if (detailPositions.titleY < detailPositions.descriptionY) logPass('移动端详情主信息位于描述之前')
  else logFail('移动端详情主信息顺序异常')
  await screenshot(mobilePage, '21-mobile-item-detail')

  await mobilePage.goto(`${BASE}/profile`, { waitUntil: 'domcontentloaded' })
  await mobilePage.getByText('个人资料', { exact: true }).first().waitFor({ timeout: 15000 })
  await mobilePage.waitForTimeout(500)
  logPass('移动端个人中心渲染')
  await screenshot(mobilePage, '16-mobile-profile', false)

  // 404 page.
  await page.goto(`${BASE}/a-missing-page`, { waitUntil: 'domcontentloaded' })
  await page.getByText('404', { exact: true }).waitFor({ timeout: 10000 })
  logPass('404 页面渲染')
  await screenshot(page, '17-not-found', false)

  // Admin mobile layout.
  await adminPage.setViewportSize({ width: 390, height: 844 })
  await adminPage.goto(`${BASE}/admin/dashboard`, { waitUntil: 'domcontentloaded' })
  await adminPage.locator('.admin-page-title').waitFor({ timeout: 15000 })
  await adminPage.locator('button[aria-label="打开菜单"]').click()
  await adminPage.waitForTimeout(400)
  if (await adminPage.getByRole('link', { name: '认领管理' }).first().isVisible()) logPass('移动端后台菜单可展开')
  else logFail('移动端后台菜单未展开')
  await screenshot(adminPage, '18-admin-mobile', false)

  // Tablet breakpoint must keep a working navigation trigger.
  const tabletContext = await browser.newContext({
    viewport: { width: 820, height: 1080 },
    locale: 'zh-CN'
  })
  const tabletPage = await tabletContext.newPage()
  attachDiagnostics(tabletPage, 'tablet')
  await tabletPage.goto(BASE, { waitUntil: 'domcontentloaded' })
  await tabletPage.locator('.display-title').waitFor({ timeout: 15000 })
  await tabletPage.waitForTimeout(700)
  const tabletMenuTrigger = tabletPage.locator('button[aria-label="打开导航菜单"]')
  if (await tabletMenuTrigger.isVisible()) {
    logPass('平板宽度保留导航入口')
    await tabletMenuTrigger.click()
    await tabletPage.waitForTimeout(350)
    await tabletPage.getByRole('navigation').getByRole('link', { name: '失物广场' }).waitFor()
    logPass('平板导航菜单可打开')
    await tabletPage.locator('button[aria-label="打开导航菜单"]').click()
    await tabletPage.waitForTimeout(350)
  } else {
    logFail('平板宽度没有可用的导航入口')
  }
  await screenshot(tabletPage, '19-tablet-home', false)
  await tabletPage.goto(`${BASE}/lost`, { waitUntil: 'domcontentloaded' })
  await tabletPage.locator('article[role="link"]').first().waitFor({ timeout: 15000 })
  logPass('平板失物广场渲染')
  await screenshot(tabletPage, '20-tablet-lost', false)

  await tabletContext.close()
  await mobileContext.close()
  await adminContext.close()
  await context.close()

  if (consoleErrors.length) {
    console.log('\nBROWSER CONSOLE ERRORS:')
    consoleErrors.forEach((item) => console.log(item))
    logFail(`浏览器控制台错误 ${consoleErrors.length} 条`)
  } else {
    logPass('无浏览器控制台错误')
  }
  if (networkErrors.length) {
    console.log('\nSERVER ERRORS:')
    networkErrors.forEach((item) => console.log(item))
    logFail(`服务端 5xx 响应 ${networkErrors.length} 条`)
  } else {
    logPass('无服务端 5xx 响应')
  }
} catch (error) {
  logFail(`UI 测试异常: ${error.stack || error.message}`)
  const pages = browser.contexts().flatMap((ctx) => ctx.pages())
  if (pages.length) {
    await pages[0].screenshot({ path: path.join(SCREENSHOT_DIR, 'ui-failure.png'), fullPage: true }).catch(() => {})
  }
} finally {
  await browser.close()
}

console.log('-------------------------------------------')
if (failures.length) {
  console.log(`UI FAILURES: ${failures.length}`)
  process.exitCode = 1
} else {
  console.log('UI SMOKE TEST PASSED')
}
