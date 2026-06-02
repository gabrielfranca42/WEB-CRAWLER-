// src/api.js
const axios = require('axios');
require('dotenv').config();

const api = axios.create({
    baseURL: process.env.API_BASE_URL || 'http://localhost:8080/api/crawler',
    headers: {
        'Content-Type': 'application/json'
    }
});

/**
 * Pede para o Java Spring a lista de URLs que devem ser checadas.
 */
const getPendingUrls = async () => {
    try {
        const response = await api.get('/urls');
        return response.data; // Array de { id, storeName, url }
    } catch (error) {
        console.error('[API Error] Falha ao buscar URLs do Backend:', error.message);
        return [];
    }
};

/**
 * Envia o preço extraído de volta para o Java Spring.
 */
const syncPrice = async (productUrlId, price) => {
    try {
        await api.post('/sync', {
            productUrlId,
            price
        });
        console.log(`[API Success] Preço sincronizado (R$ ${price}) para URL ID: ${productUrlId}`);
    } catch (error) {
        console.error(`[API Error] Falha ao sincronizar preço para URL ID ${productUrlId}:`, error.message);
    }
};

module.exports = {
    getPendingUrls,
    syncPrice
};
