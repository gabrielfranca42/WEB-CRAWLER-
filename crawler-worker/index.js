// index.js
require('dotenv').config();
const cron = require('node-cron');
const { getPendingUrls, syncPrice } = require('./src/api');
const { extractPrice } = require('./src/crawler');
const { randomDelay } = require('./src/utils');

const startDailyJob = async () => {
    console.log('============================================');
    console.log(`[Job Started] Iniciando varredura diária...`);
    
    // 1. Pede ao Backend as URLs de produtos ativos
    const urlsToProcess = await getPendingUrls();
    
    if (urlsToProcess.length === 0) {
        console.log('[Job Ended] Nenhuma URL pendente encontrada no banco.');
        return;
    }

    console.log(`[Job] Encontradas ${urlsToProcess.length} URLs para processar.`);

    // 2. Itera sobre cada URL
    for (const item of urlsToProcess) {
        console.log(`\n-> Processando URL ID [${item.id}] - Loja: ${item.storeName}`);
        
        // 3. Extrai o preço abrindo o navegador
        const price = await extractPrice(item.url, item.storeName);
        
        if (price !== null) {
            console.log(`[Success] Preço extraído: R$ ${price}`);
            
            // 4. Envia o preço de volta para o Java Spring
            // O Java irá verificar se o preço bateu o alvo e enviará o e-mail
            await syncPrice(item.id, price);
        } else {
            console.log(`[Fail] Não foi possível extrair o preço. HTML pode ter mudado ou fomos bloqueados.`);
        }

        // 5. Delay aleatório entre 40 segundos e 1 minuto e meio antes da próxima URL
        // Isso simula o comportamento de um humano fechando a aba e abrindo outra.
        await randomDelay(40000, 90000); 
    }

    console.log('\n[Job Ended] Varredura diária concluída. Dormindo...');
    console.log('============================================');
};

// Configura o Cron Job para rodar todos os dias às 03:00 da manhã
console.log('Worker Iniciado. Agendado para rodar diariamente às 03:00 AM.');
cron.schedule('0 3 * * *', () => {
    startDailyJob();
});

// DESCOMENTE A LINHA ABAIXO PARA TESTAR IMEDIATAMENTE ASSIM QUE LIGAR O SCRIPT
// startDailyJob();
