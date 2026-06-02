// src/utils.js

/**
 * Trava a execução por X milissegundos
 */
const delay = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

/**
 * Espera um tempo aleatório entre um mínimo e um máximo.
 * Essencial para imitar comportamento humano e não tomar ban.
 */
const randomDelay = async (minMs, maxMs) => {
    const time = Math.floor(Math.random() * (maxMs - minMs + 1) + minMs);
    console.log(`[Stealth] Aguardando ${(time / 1000).toFixed(1)} segundos...`);
    await delay(time);
};

module.exports = {
    delay,
    randomDelay
};
