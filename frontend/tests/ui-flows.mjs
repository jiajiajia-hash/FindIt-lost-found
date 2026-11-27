import { chromium } from 'playwright-core'
import fs from 'node:fs'
import path from 'node:path'

const BASE = process.env.FINDIT_WEB_URL || 'http://127.0.0.1:5173'
const EDGE = process.env.EDGE_PATH || 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'
const TMP = path.resolve(process.cwd(), '../.tmp/ui-flow')
const SCREENSHOT_DIR = path.resolve(process.cwd(), '../docs/screenshots')
fs.mkdirSync(TMP, { recursive: true })
fs.mkdirSync(SCREENSHOT_DIR, { recursive: true })
const UPLOAD_FIXTURE = path.join(TMP, 'test-upload.png')
fs.writeFileSync(
  UPLOAD_FIXTURE,
  Buffer.from(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=',
    'base64'
  )
)

const username = `uiflow_${Date.now().toString().slice(-9)}`
const email = `${username}@findit.edu.cn`
const password = 'UiFlow123456'
const testItemName = `UI测试保温杯${Date.now().toString().slice(-4)}`
const failures = []
const consoleErrors = []

function pass(message) {
  console.log(`PASS  ${message}`)
}
function fail(message) {
  failures.push(message)
  console.log(`FAIL  ${message}`)
}
function diagnostics(page, label) {
  page.on('pageerror', (error) => consoleErrors.push(`[${label}] ${error.message}`))
  page.on('console', (message) => {
    if (message.type() === 'error' && !message.text().includes('favicon')) {
      consoleErrors.push(`[${label}] ${message.text()}`)
    }
  })
}
async function shot(page, name) {
  await page.screenshot({ path: path.join(SCREENSHOT_DIR, `${name}.png`), fullPage: true })
  console.log(`SHOT  ${name}.png`)
}
async function login(page, identifier, pwd) {
  await page.goto(`${BASE}/login`, { waitUntil: 'domcontentloaded' })
  await page.getByPlaceholder('请输入用户名或校园邮箱').fill(identifier)
  await page.getByPlaceholder('请输入登录密码').fill(pwd)
  await page.getByRole('button', { name: /登录 FindIt/ }).click()
  await page.waitForURL((url) => !url.pathname.startsWith('/login'), { timeout: 15000 })
  await page.waitForTimeout(500)
}

const browser = await chromium.launch({
  executablePath: EDGE,
  headless: true,
  args: ['--no-sandbox', '--disable-gpu']
})

let createdFoundUrl = ''
try {
  const ownerContext = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'zh-CN' })
  const owner = await ownerContext.newPage()
  diagnostics(owner, 'owner')

  // Register a brand-new user through the real UI.
  await owner.goto(`${BASE}/register`, { waitUntil: 'domcontentloaded' })
  await owner.getByPlaceholder('字母、数字或下划线').fill(username)
  await owner.getByPlaceholder('同学们怎么称呼你').fill('UI流程用户')
  await owner.getByPlaceholder('name@example.com').fill(email)
  await owner.getByPlaceholder('至少 8 位，需包含字母和数字').fill(password)
  await owner.getByPlaceholder('请再次输入密码').fill(password)
  await owner.getByRole('button', { name: /完成注册/ }).click()
  await owner.waitForURL(/\/login/, { timeout: 15000 })
  await owner.getByText('注册成功，请使用新账号登录。').waitFor()
  pass('UI 注册流程成功')

  const identifierValue = await owner.getByPlaceholder('请输入用户名或校园邮箱').inputValue()
  if (identifierValue === email) pass('注册后邮箱自动带入登录页')
  else fail(`注册后邮箱未带入登录页: ${identifierValue}`)
  await owner.getByPlaceholder('请输入登录密码').fill(password)
  await owner.getByRole('button', { name: /登录 FindIt/ }).click()
  await owner.waitForURL((url) => url.pathname === '/', { timeout: 15000 })
  pass('新用户 UI 登录成功')

  // Publish a found item with an image through the form.
  await owner.goto(`${BASE}/publish?type=FOUND`, { waitUntil: 'domcontentloaded' })
  await owner.getByPlaceholder('例如：白色蓝牙耳机、黑色雨伞').fill(testItemName)
  const selects = owner.locator('.el-form .el-select')
  await selects.nth(0).click()
  await owner.locator('.el-select-dropdown:visible .el-select-dropdown__item').filter({ hasText: '运动器材' }).first().click()
  await selects.nth(1).click()
  await owner.locator('.el-select-dropdown:visible .el-select-dropdown__item').filter({ hasText: '白色' }).first().click()

  const timeInput = owner.getByPlaceholder('请选择具体时间')
  await timeInput.fill('2026-11-19 10:00:00')
  await timeInput.press('Enter')
  await owner.waitForTimeout(300)
  if (await timeInput.inputValue()) pass('发布时间选择成功')
  else fail('发布时间未写入')

  await owner.getByPlaceholder('例如：图书馆一楼大厅').fill('UI测试实验楼大厅')
  await owner.getByPlaceholder('微信、QQ 或手机号，仅登录用户可在详情中查看').fill('微信：ui-flow-test')
  await owner.getByPlaceholder('描述拾获物品的公开外观、拾获经过等。请不要在这里填写只有失主才知道的细节…').fill('这是 UI 自动化测试创建的招领信息。')
  await owner.getByPlaceholder('例如：白色充电盒、透明保护壳。公开特征会用于智能匹配…').fill('白色磨砂保温杯，带有黑色杯盖')
  await owner.getByPlaceholder('例如：盒盖内侧蓝色贴纸、左耳有电流声、卡号尾号 0421。只有你和管理员可见，用于核验认领人…').fill('杯底刻有 UI-TEST-2026，杯盖内圈是浅紫色')
  await owner.locator('input[type="file"]').setInputFiles(UPLOAD_FIXTURE)
  await owner.waitForFunction(() => document.querySelectorAll('img[alt^="已上传图片"]').length > 0, null, { timeout: 20000 })
  await owner.waitForTimeout(400)
  const uploaded = await owner.locator('img[alt^="已上传图片"]').count()
  if (uploaded > 0) pass('发布表单图片上传与预览')
  else fail('发布表单图片未显示')

  await owner.getByRole('button', { name: '发布招领信息', exact: true }).click()
  await owner.waitForURL(/\/found\/\d+/, { timeout: 20000 })
  createdFoundUrl = owner.url()
  await owner.locator('h1').first().waitFor()
  await owner.waitForTimeout(700)
  if ((await owner.locator('h1').first().innerText()).includes(testItemName)) pass('UI 发布招领并跳转详情')
  else fail('发布后详情标题不匹配')
  await shot(owner, '14-ui-created-item')

  // Claim from a different account.
  const claimantContext = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'zh-CN' })
  const claimant = await claimantContext.newPage()
  diagnostics(claimant, 'claimant')
  await login(claimant, 'xiaoman@findit.edu.cn', '123456')
  await claimant.goto(createdFoundUrl, { waitUntil: 'domcontentloaded' })
  await claimant.getByRole('button', { name: /申请认领/ }).click()
  await claimant.getByPlaceholder('描述你丢失物品的情况，以及你能提供的线索…').fill('UI 测试：这个保温杯是我遗失的。')
  await claimant.getByPlaceholder('请描述只有真正失主才知道的特征，例如物品内部标记、编号、购买记录等。该内容仅招领发布者和管理员可见。').fill('杯底编号 UI-TEST-2026，杯盖内圈为浅紫色。')
  await claimant.getByRole('button', { name: '提交认领申请' }).click()
  await claimant.waitForURL(/\/profile\?tab=claims/, { timeout: 15000 })
  await claimant.waitForTimeout(900)
  await claimant.getByText('待审核').first().waitFor({ timeout: 15000 })
  pass('UI 认领申请提交成功')
  await shot(claimant, '15-ui-claim-submitted')

  // Owner reviews and completes the handover.
  await owner.goto(`${BASE}/profile?tab=received`, { waitUntil: 'domcontentloaded' })
  const claimCard = owner.locator('article').filter({ hasText: '林小满' }).first()
  await claimCard.getByRole('button', { name: '通过申请' }).click({ timeout: 15000 })
  await owner.getByRole('dialog').waitFor()
  await owner.getByPlaceholder('填写核验情况或说明…').fill('UI 自动化测试：已核验特征一致')
  await owner.getByRole('button', { name: '确认通过' }).click()
  await owner.waitForTimeout(1200)
  const approvedVisible = await owner.getByText('待交接').count()
  if (approvedVisible > 0) pass('UI 审核通过认领进入待交接')
  else fail('认领审核通过后未显示待交接')

  await claimCard.getByRole('button', { name: '确认已交接' }).click({ timeout: 15000 })
  await owner.locator('.el-message-box').waitFor()
  await owner.getByRole('button', { name: '已完成交接' }).click()
  await owner.waitForTimeout(1400)
  const completedVisible = await owner.getByText('已完成').count()
  if (completedVisible > 0) pass('UI 线下交接完成')
  else fail('UI 交接完成后状态未更新')

  await owner.goto(createdFoundUrl, { waitUntil: 'domcontentloaded' })
  await owner.waitForTimeout(700)
  const returnedVisible = await owner.getByText('已归还').count()
  if (returnedVisible > 0) pass('物品状态更新为已归还')
  else fail('物品状态未更新为已归还')

  await claimant.goto(`${BASE}/profile?tab=claims`, { waitUntil: 'domcontentloaded' })
  await claimant.waitForTimeout(900)
  const claimDone = await claimant.getByText('已完成').count()
  if (claimDone > 0) pass('申请人看到认领已完成')
  else fail('申请人未看到认领完成状态')

  // Notification read interaction.
  await claimant.goto(`${BASE}/messages`, { waitUntil: 'domcontentloaded' })
  await claimant.getByRole('heading', { name: '消息中心' }).waitFor()
  const unreadTab = claimant.getByRole('button', { name: /未读/ }).first()
  if (await unreadTab.isVisible()) pass('消息中心未读筛选入口存在')
  await shot(claimant, '16-ui-messages-after-flow')

  await ownerContext.close()
  await claimantContext.close()

  if (consoleErrors.length) {
    consoleErrors.forEach((item) => console.log(item))
    fail(`UI 流程存在控制台错误 ${consoleErrors.length} 条`)
  } else {
    pass('UI 全流程无浏览器控制台错误')
  }
} catch (error) {
  fail(`UI 业务流程测试异常: ${error.stack || error.message}`)
  const pages = browser.contexts().flatMap((ctx) => ctx.pages())
  if (pages.length) {
    await pages[0].screenshot({ path: path.join(SCREENSHOT_DIR, 'ui-flow-failure.png'), fullPage: true }).catch(() => {})
  }
} finally {
  await browser.close()
}

console.log('-------------------------------------------')
if (failures.length) {
  console.log(`UI FLOW FAILURES: ${failures.length}`)
  process.exitCode = 1
} else {
  console.log('UI BUSINESS FLOW PASSED')
}
