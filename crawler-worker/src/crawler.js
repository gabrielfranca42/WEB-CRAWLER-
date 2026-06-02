// src/crawler.js
const puppeteer = require('puppeteer-extra');
const StealthPlugin = require('puppeteer-extra-plugin-stealth');

// Adiciona o plugin Stealth para burlar Cloudflare / Captchas da Amazon e ML
puppeteer.use(StealthPlugin());

/**
 * Abre o navegador e tenta ler o preço do e-commerce.
 */
const extractPrice = async (url, storeName) => {
    // Roda em modo 'headless: true' (invisível)
    // Para testar e ver o robô agir, você pode trocar para headless: false
    const browser = await puppeteer.launch({ 
        headless: "new",
        args: ['--no-sandbox', '--disable-setuid-sandbox', '--disable-dev-shm-usage']
    });
    
    const page = await browser.newPage();
    
    // Seta um viewport padrão para não parecer um bot em tela pequena
    await page.setViewport({ width: 1366, height: 768 });

    let extractedPrice = null;

    try {
        console.log(`[Crawler] Acessando: ${url}`);
        
        // waitUntil: 'domcontentloaded' faz com que ele não espere baixar imagens pesadas
        await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 60000 });

        if (storeName.toLowerCase() === 'amazon') {
            // Estratégia Amazon:
            // O preço costuma ficar no seletor .a-price .a-offscreen (Ex: "R$ 4.500,00")
            await page.waitForSelector('.a-price .a-offscreen', { timeout: 15000 }).catch(() => {});
            
            const rawPrice = await page.evaluate(() => {
                const element = document.querySelector('.a-price .a-offscreen');
                return element ? element.innerText : null;
            });
            extractedPrice = cleanPriceText(rawPrice);

        } else if (storeName.toLowerCase() === 'mercadolivre' || storeName.toLowerCase() === 'ml') {
            // Estratégia Mercado Livre:
            // Eles geralmente guardam o valor exato no atributo content de uma meta tag de preço
            await page.waitForSelector('meta[itemprop="price"]', { timeout: 15000 }).catch(() => {});
            
            const rawPrice = await page.evaluate(() => {
                const metaTag = document.querySelector('meta[itemprop="price"]');
                return metaTag ? metaTag.getAttribute('content') : null; // Geralmente já vem como "4500.00"
            });
            
            // Se falhar, tenta pegar via texto visível
            if (!rawPrice) {
                 const textPrice = await page.evaluate(() => {
                     const el = document.querySelector('.ui-pdp-price__second-line .andes-money-amount__fraction');
                     return el ? el.innerText : null;
                 });
                 extractedPrice = cleanPriceText(textPrice);
            } else {
                 extractedPrice = parseFloat(rawPrice);
            }
        }

    } catch (error) {
        console.error(`[Crawler] Erro ao extrair de ${storeName}:`, error.message);
    } finally {
        await browser.close();
    }

    return extractedPrice;
};

/**
 * Converte "R$ 4.500,99" ou "4.500" para o formato Float 4500.99
 */
const cleanPriceText = (text) => {
    if (!text) return null;
    
    // Remove "R$", espaços, pontos de milhar, e troca vírgula por ponto.
    let cleaned = text.replace(/R\$|/g, '').trim();
    cleaned = cleaned.replace(/\./g, ''); // Remove todos os pontos
    cleaned = cleaned.replace(',', '.');  // Troca a vírgula dos centavos por ponto
    
    const parsed = parseFloat(cleaned);
    return isNaN(parsed) ? null : parsed;
};

module.exports = {
    extractPrice
};
