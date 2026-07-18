package com.example.aicodemother.utils;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 截图工具类
 */
@Slf4j
public class WebScreenshotUtils {

    /**
     * WebDriver 实例（懒加载，避免静态初始化失败导致类永久不可用）
     */
    private static volatile WebDriver webDriver;

    /**
     * 初始化锁，保证线程安全
     */
    private static final ReentrantLock initLock = new ReentrantLock();

    /**
     * 标记是否已注册关闭钩子，避免重复注册
     */
    private static final AtomicBoolean shutdownHookRegistered = new AtomicBoolean(false);

    /**
     * 生成网页截图
     *
     * @param webUrl 网页URL
     * @return 压缩后的截图文件路径，失败返回null
     */
    public static String saveWebPageScreenshot(String webUrl) {
        //非空校验
        if (StrUtil.isBlank(webUrl)) {
            log.error("网页截图失败，URL为空");
            return null;
        }
        try {
            // 创建临时目录
            String rootPath = System.getProperty("user.dir") + File.separator + "tmp" + File.separator + "screenshots"
                    + File.separator + UUID.randomUUID().toString().substring(0, 8);
            FileUtil.mkdir(rootPath);
            // 图片后缀
            final String IMAGE_SUFFIX = ".png";
            // 原始截图文件路径
            String imageSavePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + IMAGE_SUFFIX;
            // 访问网页
            WebDriver driver = getWebDriver();
            driver.get(webUrl);
            // 等待页面加载完成
            waitForPageLoad(driver);
            // 截图
            byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            // 保存原始图片
            saveImage(screenshotBytes, imageSavePath);
            log.info("原始截图保存成功: {}", imageSavePath);
            // 压缩图片
            final String COMPRESSION_SUFFIX = "_compressed.jpg";
            String compressedImagePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + COMPRESSION_SUFFIX;
            compressImage(imageSavePath, compressedImagePath);
            log.info("压缩图片保存成功: {}", compressedImagePath);
            // 删除原始图片，只保留压缩图片
            FileUtil.del(imageSavePath);
            return compressedImagePath;
        } catch (Exception e) {
            log.error("网页截图失败: {}", webUrl, e);
            return null;
        }
    }

    /**
     * 获取 WebDriver 实例（懒加载，线程安全）
     * 首次调用时初始化，后续直接返回已有实例
     * 与静态代码块方案不同：即使初始化失败，下次调用也可以重新尝试
     */
    private static WebDriver getWebDriver() {
        if (webDriver == null) {
            initLock.lock();
            try {
                if (webDriver == null) {
                    // 首次初始化时注册 JVM 关闭钩子
                    registerShutdownHook();
                    final int DEFAULT_WIDTH = 1600;
                    final int DEFAULT_HEIGHT = 900;
                    webDriver = initChromeDriver(DEFAULT_WIDTH, DEFAULT_HEIGHT);
                }
            } finally {
                initLock.unlock();
            }
        }
        return webDriver;
    }

    /**
     * 注册 JVM 关闭钩子，确保应用停止时正确释放驱动资源
     */
    private static void registerShutdownHook() {
        if (shutdownHookRegistered.compareAndSet(false, true)) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (webDriver != null) {
                    try {
                        webDriver.quit();
                        log.info("Chrome WebDriver 已正常关闭");
                    } catch (Exception e) {
                        log.warn("关闭 Chrome WebDriver 时出现异常", e);
                    }
                }
            }, "chrome-driver-shutdown-hook"));
        }
    }

    /**
     * 初始化 Chrome 浏览器驱动
     * <p>
     * 策略：不从 WebDriverManager / CfT 自动下载（CfT 仓库不包含旧版 Chrome 的驱动），
     * 而是从旧版 ChromeDriver 存储下载，缓存到本地 tmp/chromedriver 目录，
     * 然后通过系统属性指定驱动路径后创建 ChromeDriver。
     */
    private static WebDriver initChromeDriver(int width, int height) {
        try {
            // 1. 确保本地有匹配的 ChromeDriver
            String driverPath = ensureChromeDriverAvailable();
            System.setProperty("webdriver.chrome.driver", driverPath);

            // 2. 配置 Chrome 选项
            ChromeOptions options = new ChromeOptions();
            // 无头模式
            options.addArguments("--headless");
            // 禁用GPU（在某些环境下避免问题）
            options.addArguments("--disable-gpu");
            // 禁用沙盒模式（Docker环境需要）
            options.addArguments("--no-sandbox");
            // 禁用开发者shm使用
            options.addArguments("--disable-dev-shm-usage");
            // 设置窗口大小
            options.addArguments(String.format("--window-size=%d,%d", width, height));
            // 禁用扩展
            options.addArguments("--disable-extensions");
            // 设置用户代理
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");

            // 3. 创建驱动
            WebDriver driver = new ChromeDriver(options);
            // 设置页面加载超时
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            // 设置隐式等待
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            return driver;
        } catch (Exception e) {
            log.error("初始化 Chrome 浏览器失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "初始化 Chrome 浏览器失败");
        }
    }

    /**
     * 确保本地有与当前 Chrome 浏览器版本匹配的 ChromeDriver
     * <p>
     * 从旧版 ChromeDriver 存储下载（chromedriver.storage.googleapis.com），
     * 因为 Chrome for Testing 仓库不保留旧版 Chrome 的驱动。
     * 自动适配 Windows / Linux / macOS 下载对应平台的驱动包。
     *
     * @return ChromeDriver 可执行文件路径
     */
    private static String ensureChromeDriverAvailable() {
        String driverDir = System.getProperty("user.dir") + File.separator + "tmp" + File.separator + "chromedriver";
        String driverName = isWindows() ? "chromedriver.exe" : "chromedriver";
        String driverPath = driverDir + File.separator + driverName;
        File driverFile = new File(driverPath);

        if (driverFile.exists()) {
            log.info("使用本地缓存的 ChromeDriver: {}", driverPath);
            return driverPath;
        }

        // 检测本机 Chrome 版本
        String chromeVersion = detectLocalChromeVersion();
        log.info("检测到本机 Chrome 版本: {}", chromeVersion);

        if (StrUtil.isBlank(chromeVersion)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "无法检测本机 Chrome 浏览器版本，请确认 Chrome 已安装");
        }

        // 根据操作系统选择对应的驱动包
        String platformZip;
        if (isWindows()) {
            platformZip = "chromedriver_win32.zip";
        } else if (isMac()) {
            // macOS 区分 Intel 和 Apple Silicon
            String osArch = System.getProperty("os.arch", "").toLowerCase();
            platformZip = osArch.contains("aarch64") || osArch.contains("arm")
                    ? "chromedriver_mac_arm64.zip"
                    : "chromedriver_mac64.zip";
        } else {
            platformZip = "chromedriver_linux64.zip";
        }

        // 多源回退下载策略（按优先级依次尝试）
        FileUtil.mkdir(driverDir);

        // ① Google 旧版存储 — 精确版本
        if (tryDownloadFromGoogleStorage(chromeVersion, platformZip, driverDir, driverFile)) {
            return driverPath;
        }

        // ② Google 旧版存储 — LATEST_RELEASE 端点（找同主版本的最新可用驱动）
        log.info("精确版本 {} 在 Google 旧版存储中不存在，尝试 LATEST_RELEASE 端点", chromeVersion);
        String latestVersion = queryGoogleLatestRelease(chromeVersion);
        if (StrUtil.isNotBlank(latestVersion)) {
            log.info("LATEST_RELEASE 返回可用版本: {}", latestVersion);
            if (tryDownloadFromGoogleStorage(latestVersion, platformZip, driverDir, driverFile)) {
                return driverPath;
            }
        }

        // ③ npm 镜像（npmmirror.com）— 精确版本
        log.info("尝试从 npm 镜像下载: {}", chromeVersion);
        if (tryDownloadFromNpmMirror(chromeVersion, platformZip, driverDir, driverFile)) {
            return driverPath;
        }

        // ④ Chrome for Testing JSON API — 查找同主版本在 CfT 中的实际可用版本
        log.info("尝试通过 Chrome for Testing API 查找可用版本");
        String cftVersion = queryCftVersionForMajor(chromeVersion);
        if (StrUtil.isNotBlank(cftVersion)) {
            log.info("CfT API 返回可用版本: {}", cftVersion);
            if (tryDownloadFromCft(cftVersion, platformZip, driverDir, driverFile)) {
                return driverPath;
            }
        }

        // ⑤ 最后兜底：直接用本机 Chrome 精确版本号尝试 CfT 二进制下载
        //    （CfT 使用 win64/linux64/mac-* 路径，此前旧版存储的 win32 路径不适用）
        log.info("最后尝试：CfT 二进制直连，版本: {}", chromeVersion);
        if (tryDownloadFromCft(chromeVersion, platformZip, driverDir, driverFile)) {
            return driverPath;
        }

        throw new BusinessException(ErrorCode.SYSTEM_ERROR,
                "所有下载源均失败，请手动下载 ChromeDriver " + chromeVersion + " 并放置到: " + driverPath);
    }

    /**
     * 从 Google 旧版 ChromeDriver 存储下载指定版本。
     */
    private static boolean tryDownloadFromGoogleStorage(String version, String platformZip,
                                                         String driverDir, File driverFile) {
        String url = "https://chromedriver.storage.googleapis.com/" + version + "/" + platformZip;
        return downloadAndExtract(url, platformZip, driverDir, driverFile);
    }

    /**
     * 从 npmmirror 镜像下载指定版本。
     */
    private static boolean tryDownloadFromNpmMirror(String version, String platformZip,
                                                     String driverDir, File driverFile) {
        String url = "https://registry.npmmirror.com/-/binary/chromedriver/"
                + version + "/" + platformZip;
        return downloadAndExtract(url, platformZip, driverDir, driverFile);
    }

    /**
     * 从 Chrome for Testing 存储下载指定版本。
     */
    private static boolean tryDownloadFromCft(String version, String platformZip,
                                               String driverDir, File driverFile) {
        // CfT 使用不同的平台命名：win64 / linux64 / mac-x64 / mac-arm64
        String cftPlatform;
        String cftZipName;
        if (isWindows()) {
            cftPlatform = "win64";
            cftZipName = "chromedriver-win64.zip";
        } else if (isMac()) {
            String osArch = System.getProperty("os.arch", "").toLowerCase();
            if (osArch.contains("aarch64") || osArch.contains("arm")) {
                cftPlatform = "mac-arm64";
                cftZipName = "chromedriver-mac-arm64.zip";
            } else {
                cftPlatform = "mac-x64";
                cftZipName = "chromedriver-mac-x64.zip";
            }
        } else {
            cftPlatform = "linux64";
            cftZipName = "chromedriver-linux64.zip";
        }

        String url = "https://storage.googleapis.com/chrome-for-testing-public/"
                + version + "/" + cftPlatform + "/" + cftZipName;
        // CfT ZIP 内部结构为 chromedriver-{platform}/chromedriver(.exe)
        return downloadAndExtractCft(url, cftZipName, cftPlatform, driverDir, driverFile);
    }

    /**
     * 下载 ZIP 并解压，检查目标文件是否存在。
     */
    private static boolean downloadAndExtract(String downloadUrl, String platformZip,
                                               String driverDir, File driverFile) {
        File zipFile = new File(driverDir, platformZip);
        try {
            log.info("下载: {}", downloadUrl);
            HttpUtil.downloadFile(downloadUrl, zipFile);
            ZipUtil.unzip(zipFile, new File(driverDir));
            FileUtil.del(zipFile);

            if (driverFile.exists()) {
                if (!isWindows()) {
                    driverFile.setExecutable(true);
                }
                log.info("ChromeDriver 下载成功: {}", driverFile.getAbsolutePath());
                return true;
            }
            log.warn("解压后未找到: {}", driverFile.getAbsolutePath());
            return false;
        } catch (Exception e) {
            log.warn("下载失败 [{}]: {}", downloadUrl, e.getMessage());
            FileUtil.del(zipFile);
            FileUtil.del(driverFile);
            return false;
        }
    }

    /**
     * CfT 包的 ZIP 内部结构是 chromedriver-{platform}/chromedriver.exe，
     * 需要把可执行文件移到 driverDir 根目录。
     */
    private static boolean downloadAndExtractCft(String downloadUrl, String cftZipName,
                                                  String cftPlatform, String driverDir, File driverFile) {
        File zipFile = new File(driverDir, cftZipName);
        try {
            log.info("下载 [CfT]: {}", downloadUrl);
            HttpUtil.downloadFile(downloadUrl, zipFile);

            // CfT 解压到临时子目录
            File extractDir = new File(driverDir, "_cft_extract");
            FileUtil.mkdir(extractDir);
            ZipUtil.unzip(zipFile, extractDir);
            FileUtil.del(zipFile);

            // 在子目录中递归查找 chromedriver(.exe)
            String driverName = isWindows() ? "chromedriver.exe" : "chromedriver";
            File found = findFileRecursive(extractDir, driverName);
            if (found != null && found.renameTo(driverFile)) {
                FileUtil.del(extractDir);
                if (!isWindows()) {
                    driverFile.setExecutable(true);
                }
                log.info("ChromeDriver [CfT] 下载成功: {}", driverFile.getAbsolutePath());
                return true;
            }
            FileUtil.del(extractDir);
            log.warn("CfT 解压后未找到可执行文件");
            return false;
        } catch (Exception e) {
            log.warn("CfT 下载失败 [{}]: {}", downloadUrl, e.getMessage());
            FileUtil.del(zipFile);
            FileUtil.del(new File(driverDir, "_cft_extract"));
            FileUtil.del(driverFile);
            return false;
        }
    }

    /**
     * 递归查找指定文件名的文件。
     */
    private static File findFileRecursive(File dir, String fileName) {
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().equals(fileName)) {
                return f;
            }
            if (f.isDirectory()) {
                File found = findFileRecursive(f, fileName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * 查询 Google 旧版 ChromeDriver 存储的 LATEST_RELEASE_<major> 端点。
     */
    private static String queryGoogleLatestRelease(String chromeVersion) {
        try {
            String major = chromeVersion.split("\\.")[0];
            String url = "https://chromedriver.storage.googleapis.com/LATEST_RELEASE_" + major;
            log.info("查询: {}", url);
            String result = cn.hutool.http.HttpUtil.get(url);
            log.info("LATEST_RELEASE 响应: {}", StrUtil.isBlank(result) ? "(空)" : result.trim());
            if (StrUtil.isNotBlank(result) && result.trim().matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
                return result.trim();
            }
        } catch (Exception e) {
            log.warn("查询 LATEST_RELEASE 失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 通过 Chrome for Testing 的 JSON API 查询指定主版本号对应的可用完整版本。
     * <p>
     * 优先使用 GCS 直连地址（国内可访问），回退到 GitHub Pages。
     */
    private static String queryCftVersionForMajor(String chromeVersion) {
        String major = chromeVersion.split("\\.")[0];

        // ① GCS 直连（国内可访问）
        String[] apiUrls = {
                "https://storage.googleapis.com/chrome-for-testing-public/latest-versions-per-milestone-with-downloads.json",
                "https://googlechromelabs.github.io/chrome-for-testing/latest-versions-per-milestone-with-downloads.json"
        };

        for (String apiUrl : apiUrls) {
            String version = queryCftApi(apiUrl, major);
            if (version != null) {
                return version;
            }
        }
        return null;
    }

    private static String queryCftApi(String apiUrl, String major) {
        try {
            log.info("查询 CfT API: {}", apiUrl);
            String jsonStr = cn.hutool.http.HttpUtil.get(apiUrl);
            if (StrUtil.isBlank(jsonStr)) {
                return null;
            }
            cn.hutool.json.JSONObject json = new cn.hutool.json.JSONObject(jsonStr);
            cn.hutool.json.JSONObject milestones = json.getJSONObject("milestones");
            if (milestones == null || !milestones.containsKey(major)) {
                log.warn("CfT API 中未找到主版本 {}", major);
                return null;
            }
            cn.hutool.json.JSONObject milestone = milestones.getJSONObject(major);
            String cftVersion = milestone.getStr("version");
            log.info("CfT API 返回: milestone={}, version={}", major, cftVersion);
            return cftVersion;
        } catch (Exception e) {
            log.warn("查询 CfT API [{}] 失败: {}", apiUrl, e.getMessage());
        }
        return null;
    }

    /**
     * 检测本机已安装的 Chrome / Chromium 浏览器版本
     * <p>
     * 先按操作系统搜索已知安装路径，再执行 --version 获取版本号。
     * 返回格式如 "150.0.7871.129"，未找到返回 null。
     */
    private static String detectLocalChromeVersion() {
        // Windows：注册表优先
        if (isWindows()) {
            String regVersion = detectChromeVersionFromRegistry();
            if (regVersion != null) {
                return regVersion;
            }
        }

        // 按 OS 收集可能的 Chrome/Chromium 路径
        String[] searchPaths = getChromeSearchPaths();
        for (String chromePath : searchPaths) {
            String version = detectVersionFromBinary(chromePath);
            if (version != null) {
                return version;
            }
        }

        return null;
    }

    /**
     * Windows：通过注册表获取 Chrome 版本
     */
    private static String detectChromeVersionFromRegistry() {
        try {
            Process process = Runtime.getRuntime().exec(
                    new String[]{"reg", "query",
                            "HKEY_CURRENT_USER\\Software\\Google\\Chrome\\BLBeacon", "/v", "version"});
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("REG_SZ")) {
                    return parseVersion(line.trim());
                }
            }
            process.waitFor();
        } catch (Exception e) {
            log.debug("通过注册表获取 Chrome 版本失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 通过执行 chrome --version 获取版本
     */
    private static String detectVersionFromBinary(String binaryPath) {
        try {
            File binaryFile = new File(binaryPath);
            if (!binaryFile.exists()) {
                return null;
            }
            // Linux/macOS 直接执行，Windows 需要 cmd /c 包裹
            String[] cmd = isWindows()
                    ? new String[]{"cmd", "/c", "\"" + binaryPath + "\"", "--version"}
                    : new String[]{binaryPath, "--version"};

            Process process = Runtime.getRuntime().exec(cmd);
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()));
            String output = reader.readLine();
            // 也读 stderr（某些版本输出到 stderr）
            if (output == null) {
                java.io.BufferedReader errReader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(process.getErrorStream()));
                output = errReader.readLine();
            }
            process.waitFor();

            if (output != null && (output.contains("Chrome") || output.contains("Chromium"))) {
                return parseVersion(output.trim());
            }
        } catch (Exception e) {
            log.debug("通过 {} 获取版本失败: {}", binaryPath, e.getMessage());
        }
        return null;
    }

    /**
     * 根据操作系统返回可能的 Chrome/Chromium 安装路径
     */
    private static String[] getChromeSearchPaths() {
        if (isWindows()) {
            return new String[]{
                    "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
                    "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
                    System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe"
            };
        } else if (isMac()) {
            return new String[]{
                    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
                    "/Applications/Chromium.app/Contents/MacOS/Chromium"
            };
        } else {
            // Linux：覆盖常见发行版和 Snap 安装路径
            return new String[]{
                    "/usr/bin/google-chrome",
                    "/usr/bin/google-chrome-stable",
                    "/usr/bin/chromium-browser",
                    "/usr/bin/chromium",
                    "/snap/bin/chromium",
                    "/opt/google/chrome/chrome"
            };
        }
    }

    /**
     * 从命令行输出中提取版本号（x.x.x.x 格式）
     */
    private static String parseVersion(String outputLine) {
        String[] parts = outputLine.split("\\s+");
        String version = parts[parts.length - 1];
        if (version.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
            return version;
        }
        return null;
    }

    /**
     * 当前操作系统是否为 Windows
     */
    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    /**
     * 当前操作系统是否为 macOS
     */
    private static boolean isMac() {
        return System.getProperty("os.name", "").toLowerCase().contains("mac");
    }

    /**
     * 保存图片到文件
     */
    private static void saveImage(byte[] imageBytes, String imagePath) {
        try {
            FileUtil.writeBytes(imageBytes, imagePath);
        } catch (Exception e) {
            log.error("保存图片失败: {}", imagePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "保存图片失败");
        }
    }

    /**
     * 压缩图片
     */
    private static void compressImage(String originalImagePath, String compressedImagePath) {
        // 压缩图片质量（0.1 = 10% 质量）
        final float COMPRESSION_QUALITY = 0.3f;
        try {
            ImgUtil.compress(
                    FileUtil.file(originalImagePath),
                    FileUtil.file(compressedImagePath),
                    COMPRESSION_QUALITY
            );
        } catch (Exception e) {
            log.error("压缩图片失败: {} -> {}", originalImagePath, compressedImagePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "压缩图片失败");
        }
    }

    /**
     * 等待页面加载完成
     */
    private static void waitForPageLoad(WebDriver driver) {
        try {
            // 创建等待页面加载对象
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            // 等待 document.readyState 为complete
            wait.until(webDriver ->
                    ((JavascriptExecutor) webDriver).executeScript("return document.readyState")
                            .equals("complete")
            );
            // 额外等待一段时间，确保动态内容加载完成
            Thread.sleep(2000);
            log.info("页面加载完成");
        } catch (Exception e) {
            log.error("等待页面加载时出现异常，继续执行截图", e);
        }
    }




}

