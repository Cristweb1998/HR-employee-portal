const API_URL = 'http://localhost:8080/api';
let currentUser = null;

document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    document.getElementById('login-error').innerText = '';

    try {
        const response = await fetch(`${API_URL}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (!response.ok) throw new Error('Credenziali non valide');

        currentUser = await response.json();
        await mostraDashboard();
    } catch (err) {
        document.getElementById('login-error').innerText = err.message;
    }
});

function logout() {
    currentUser = null;
    document.getElementById('richieste-tbody').innerHTML = '';
    document.getElementById('ultima-timbratura').innerHTML = '';
    document.getElementById('login-error').innerText = '';
    document.getElementById('richiesta-form').reset();
    document.getElementById('dashboard-section').style.display = 'none';
    document.getElementById('login-section').style.display = 'flex';
}

async function mostraDashboard() {
    document.getElementById('login-section').style.display = 'none';
    document.getElementById('dashboard-section').style.display = 'block';

    document.getElementById('user-welcome').innerText = `${currentUser.nome} ${currentUser.cognome}`;
    document.getElementById('user-badge').innerText = currentUser.ruolo;

    await Promise.all([
        caricaRiepilogo(),
        caricaRichieste(),
        caricaTimbrature()
    ]);
}

async function caricaRiepilogo() {
    try {
        const res = await fetch(`${API_URL}/dipendenti/${currentUser.id}/riepilogo`);
        if (!res.ok) throw new Error('Errore nel recupero del riepilogo');
        const data = await res.json();

        document.getElementById('ferie-residue').innerText = `${data.oreFerieResidue} ore`;
        document.getElementById('ferie-dettaglio').innerText = `Maturate: ${data.oreFerieMaturate}h | Usate: ${data.oreFerieUsate}h`;

        document.getElementById('permessi-residui').innerText = `${data.orePermessiResidui} ore`;
        document.getElementById('permessi-dettaglio').innerText = `Maturati: ${data.orePermessiMaturati}h | Usati: ${data.orePermessiUsati}h`;

        document.getElementById('anzianita-val').innerText = `${data.mesiAnzianita} mesi`;
        document.getElementById('data-assunzione-val').innerText = `Assunzione: ${currentUser.dataAssunzione}`;
    } catch (err) {
        console.error('Errore caricamento riepilogo:', err);
    }
}

async function caricaRichieste() {
    try {
        const res = await fetch(`${API_URL}/dipendenti/${currentUser.id}/richieste`);
        if (!res.ok) throw new Error('Errore nel recupero delle richieste');
        const richieste = await res.json();

        const tbody = document.getElementById('richieste-tbody');
        tbody.innerHTML = '';

        richieste.forEach(r => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><b>${r.tipoRichiesta}</b></td>
                <td>${r.dataInizio.replace('T', ' ')} <br>➔ ${r.dataFine.replace('T', ' ')}</td>
                <td>${r.oreTotali}h</td>
                <td>${r.motivazione || '-'}</td>
                <td><span class="status-badge status-${r.stato.toLowerCase()}">${r.stato}</span></td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        console.error('Errore caricamento richieste:', err);
    }
}

async function caricaTimbrature() {
    const box = document.getElementById('ultima-timbratura');
    if (!box || !currentUser) return;

    try {
        const res = await fetch(`${API_URL}/dipendenti/${currentUser.id}/timbrature`);
        if (!res.ok) throw new Error('Errore nel recupero delle timbrature');
        const lista = await res.json();

        if (!lista.length) {
            box.innerHTML = '<p class="kpi-sub">Nessuna timbratura registrata.</p>';
            return;
        }

        const ultima = lista[0];
        const t = ultima.timbratura;
        const uscitaText = t.oraUscita ? ` · Uscita ${t.oraUscita}` : '';
        const statoOre = ultima.oreLavorate != null ? `${ultima.oreLavorate}h` : 'In corso';

        box.innerHTML = `
            <p class="kpi-sub">
                <strong>Ultima timbratura:</strong> ${t.dataLavoro} · Entrata ${t.oraEntrata}${uscitaText} ·
                <strong>${t.modalita}</strong> (${statoOre})
            </p>
        `;
    } catch (err) {
        console.error('Errore caricamento timbrature:', err);
        box.innerHTML = '<p class="kpi-sub">Impossibile caricare le timbrature.</p>';
    }
}

async function timbraEntrata() {
    const modalita = document.getElementById('modalita-timbratura').value;
    try {
        const res = await fetch(`${API_URL}/dipendenti/${currentUser.id}/timbrature/entrata`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ modalita, note: 'Timbratura web' })
        });
        if (res.ok) {
            alert('Timbratura di entrata registrata con successo!');
            await caricaTimbrature();
        }
    } catch (err) {
        alert('Errore durante la timbratura');
    }
}

async function inviaRichiesta(e) {
    e.preventDefault();
    const body = {
        tipoRichiesta: document.getElementById('tipo-richiesta').value,
        oreTotali: Number(document.getElementById('ore-totali').value),
        dataInizio: document.getElementById('data-inizio').value,
        dataFine: document.getElementById('data-fine').value,
        motivazione: document.getElementById('motivazione').value
    };

    try {
        const res = await fetch(`${API_URL}/dipendenti/${currentUser.id}/richieste`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });

        if (res.ok) {
            alert('Richiesta inviata con successo!');
            document.getElementById('richiesta-form').reset();
            await caricaRiepilogo();
            await caricaRichieste();
        } else {
            const text = await res.text();
            let messaggio = 'Errore durante l\'invio della richiesta';
            try {
                const errData = JSON.parse(text);
                messaggio = errData.errore || errData.message || messaggio;
            } catch (_) {
                if (text) messaggio = text;
            }
            alert('Errore: ' + messaggio);
        }
    } catch (err) {
        alert('Errore di connessione al server');
    }
}