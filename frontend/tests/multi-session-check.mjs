import { chromium } from 'playwright-core'

const BASE = process.env.FINDIT_WEB_URL || 'http://127.0.0.1:5173'
const EDGE = process.env.EDGE_PATH || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'
const browser = await chromium.launch({ executablePath: EDGE, headless: true, args: ['--no-sandbox'] })
const failures = []
const errors = []

function check(name, condition, detail = '') {
  if (condition) console.log(`PASS  ${name}`)
  else {
    failures.push(name)
    console.log(`FAIL  ${name}${detail ? ` — ${detail}` : ''}`)
  }
}

async function credentialLogin(page, identifier, password) {
  await page.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await page.getByPlaceholder('请输入用户名或校园邮箱').fill(identifier)
  await page.getByPlaceholder('请输入登录密码').fill(password)
  await page.getByRole('button', { name: /登录 FindIt/ }).click()
  await page.waitForURL((url) => !url.pathname.startsWith('/login'))
  await page.waitForTimeout(500)
}

try {
  const context = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'zh-CN' })
  const userPage = await context.newPage()
  const adminPage = await context.newPage()
  const thirdPage = await context.newPage()
  for (const [page, label] of [[userPage, 'user'], [adminPage, 'admin'], [thirdPage, 'third']]) {
    page.on('pageerror', (e) => errors.push(`${label}: ${e.message}`))
    page.on('console', (m) => {
      if (m.type() === 'error' && !m.text().includes('favicon')) errors.push(`${label}: ${m.text()}`)
    })
  }

  // Load all tabs as guests before any session is written.
  await Promise.all([
    userPage.goto(BASE, { waitUntil: 'domcontentloaded' }),
    adminPage.goto(BASE, { waitUntil: 'domcontentloaded' }),
    thirdPage.goto(BASE, { waitUntil: 'domcontentloaded' })
  ])
  await userPage.waitForTimeout(400)

  await credentialLogin(userPage, 'xiaoman@findit.edu.cn', '123456')
  await credentialLogin(adminPage, 'admin@findit.edu.cn', '123456')
  await credentialLogin(thirdPage, 'chenyu@findit.edu.cn', '123456')

  const tokens = await Promise.all([
    userPage.evaluate(() => sessionStorage.getItem('findit_token')),
    adminPage.evaluate(() => sessionStorage.getItem('findit_token')),
    thirdPage.evaluate(() => sessionStorage.getItem('findit_token'))
  ])
  check('三个标签页拥有独立 Token', new Set(tokens).size === 3)

  await userPage.goto(`${BASE}/profile`, { waitUntil: 'domcontentloaded' })
  await userPage.waitForTimeout(800)
  check('用户标签页仍为林小满', (await userPage.locator('h1').first().innerText()).includes('林小满'))
  check('用户标签页无刷新失败', !(await userPage.getByText('数据刷新失败').count()))

  await adminPage.goto(`${BASE}/admin/dashboard`, { waitUntil: 'domcontentloaded' })
  await adminPage.waitForTimeout(800)
  check('管理员标签页仍可访问后台', new URL(adminPage.url()).pathname === '/admin/dashboard')
  check('管理员标签页无刷新失败', !(await adminPage.getByText('数据刷新失败').count()))

  await thirdPage.goto(`${BASE}/profile`, { waitUntil: 'domcontentloaded' })
  await thirdPage.waitForTimeout(700)
  check('第三个用户标签页仍为陈屿', (await thirdPage.locator('h1').first().innerText()).includes('陈屿'))

  await userPage.reload({ waitUntil: 'domcontentloaded' })
  await userPage.waitForTimeout(700)
  check('用户标签页刷新后保持账号', (await userPage.locator('h1').first().innerText()).includes('林小满'))

  await adminPage.reload({ waitUntil: 'domcontentloaded' })
  await adminPage.waitForTimeout(700)
  check('管理员标签页刷新后仍为后台权限', new URL(adminPage.url()).pathname === '/admin/dashboard')

  await context.close()
} catch (error) {
  failures.push('multi-session exception')
  errors.push(error.stack || error.message)
} finally {
  await browser.close()
}

const filteredErrors = errors.filter((item) => !item.includes('favicon'))
check('多标签页测试无控制台错误', filteredErrors.length === 0, filteredErrors.join(' | '))
console.log('-------------------------------------------')
console.log(failures.length ? `MULTI-SESSION FAILURES=${failures.length}` : 'MULTI-SESSION CHECK PASSED')
if (failures.length) process.exitCode = 1
