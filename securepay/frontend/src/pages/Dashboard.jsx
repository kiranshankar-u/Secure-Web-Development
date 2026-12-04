import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

export default function Dashboard() {
    const navigate = useNavigate()
    const [user, setUser] = useState(null)
    const [balance, setBalance] = useState(null)
    const [transactions, setTransactions] = useState([])
    const [ledger, setLedger] = useState([])
    const [form, setForm] = useState({ receiverWalletId: '', amount: '', description: '' })
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')
    const [busy, setBusy] = useState(false)
    const [depositAmount, setDepositAmount] = useState('')
    const [depositBusy, setDepositBusy] = useState(false)
    const depositKeyRef = useRef(crypto.randomUUID())

    // One idempotency key per payment attempt; reused if the same form is retried
    const keyRef = useRef(crypto.randomUUID())

    const loadData = async () => {
        const [b, t, l] = await Promise.all([
            api('/api/wallets/me/balance'),
            api('/api/wallets/me/transactions?page=0&size=10'),
            api('/api/wallets/me/ledger?page=0&size=10'),
        ])
        setBalance(b)
        setTransactions(t.items)
        setLedger(l.items)
    }

    const handleError = (err) => {
        if (err.status === 401) navigate('/login')
        else setError(err.message)
    }

    useEffect(() => {
        api('/api/auth/me')
            .then((me) => {
                if (me.role === 'ADMIN') {
                    navigate('/admin')
                    return
                }
                setUser(me)
                return loadData()
            })
            .catch(handleError)
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [])

    const setField = (name) => (e) => {
        setForm({ ...form, [name]: e.target.value })
        keyRef.current = crypto.randomUUID() // changed details = a new payment
    }

    const handlePayment = async (e) => {
        e.preventDefault()
        setError('')
        setMessage('')

        const amount = Number(form.amount)
        if (!Number.isFinite(amount) || amount <= 0) {
            setError('Enter an amount greater than zero.')
            return
        }
        if (!/^[0-9a-fA-F-]{36}$/.test(form.receiverWalletId.trim())) {
            setError('Receiver wallet ID must be a valid UUID.')
            return
        }

        setBusy(true)
        try {
            const res = await api('/api/payments', {
                method: 'POST',
                headers: { 'Idempotency-Key': keyRef.current },
                body: {
                    receiverWalletId: form.receiverWalletId.trim(),
                    amount,
                    description: form.description.trim() || null,
                },
            })
            setMessage(`Payment ${res.status}: ${res.amount} ${res.currency}`)
            setForm({ receiverWalletId: '', amount: '', description: '' })
            keyRef.current = crypto.randomUUID()   // new key only after success
            await loadData()
        } catch (err) {
            handleError(err)                       // key kept, so a retry can't pay twice
        } finally {
            setBusy(false)
        }
    }

    const handleDeposit = async (e) => {
        e.preventDefault()
        setError('')
        setMessage('')

        const amount = Number(depositAmount)

        if (
            !Number.isFinite(amount) ||
            amount <= 0 ||
            amount > 10000 ||
            !/^\d+(\.\d{1,2})?$/.test(depositAmount)
        ) {
            setError('Enter a valid deposit amount between 0.01 and 10000, with up to 2 decimal places.')
            return
        }

        setDepositBusy(true)

        try {
            await api('/api/wallets/me/deposit', {
                method: 'POST',
                headers: {
                    'Idempotency-Key': depositKeyRef.current,
                },
                body: {
                    amount,
                },
            })

            setMessage(`Deposit of ${amount.toFixed(2)} EUR completed successfully.`)
            setDepositAmount('')
            depositKeyRef.current = crypto.randomUUID()

            await loadData()
        } catch (err) {
            handleError(err)
        } finally {
            setDepositBusy(false)
        }
    }
    const handleLogout = async () => {
        try {
            await api('/api/auth/logout', { method: 'POST' })
        } catch {
            // go to login even if the call fails
        }
        navigate('/login')
    }

    if (!user) return <p>{error || 'Loading…'}</p>

    return (
        <div style={{ maxWidth: 900, margin: '0 auto', padding: 16 }}>
            <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h1>SecurePay</h1>
                <button onClick={handleLogout}>Log out</button>
            </header>

            <p>Welcome, <strong>{user.email}</strong></p>

            {error && <p role="alert" style={{ color: 'crimson' }}>{error}</p>}
            {message && <p role="status" style={{ color: 'green' }}>{message}</p>}

            <section>
                <h2>Wallet</h2>
                {balance && <p style={{ fontSize: 24 }}>{balance.balance} {balance.currency}</p>}
            </section>
            <section>
                <h2>Add money to wallet</h2>
                <form onSubmit={handleDeposit} style={{ display: 'grid', gap: 8, maxWidth: 420 }}>
                    <input type="number" step="0.01" min="0.01" max="10000" placeholder="Deposit amount (EUR)" value={depositAmount} onChange={(e) => { setDepositAmount(e.target.value)
                        depositKeyRef.current = crypto.randomUUID()}} required/>
                    <button type="submit" disabled={depositBusy}>
                        {depositBusy ? 'Processing…' : 'Deposit'}
                    </button>
                </form>
                <p>Maximum deposit: €10,000.00</p>
            </section>
            <section>
                <h2>Send money</h2>
                <form onSubmit={handlePayment} style={{ display: 'grid', gap: 8, maxWidth: 420 }}>
                    <input
                        placeholder="Receiver wallet ID"
                        value={form.receiverWalletId}
                        onChange={setField('receiverWalletId')}
                        required
                    />
                    <input
                        type="number"
                        step="0.01"
                        min="0.01"
                        max="10000"
                        placeholder="Amount (EUR)"
                        value={form.amount}
                        onChange={setField('amount')}
                        required
                    />
                    <input
                        placeholder="Description (optional)"
                        maxLength={255}
                        value={form.description}
                        onChange={setField('description')}
                    />
                    <button type="submit" disabled={busy}>{busy ? 'Sending…' : 'Send'}</button>
                </form>
            </section>

            <section>
                <h2>Recent transactions</h2>
                <table>
                    <thead>
                    <tr><th>Date</th><th>Direction</th><th>Amount</th><th>Status</th><th>Note</th></tr>
                    </thead>
                    <tbody>
                    {transactions.map((t) => (
                        <tr key={t.transactionId}>
                            <td>{new Date(t.createdAt).toLocaleString()}</td>
                            <td>{t.direction}</td>
                            <td>{t.amount} {t.currency}</td>
                            <td>{t.status}</td>
                            <td>{t.description}</td>
                        </tr>
                    ))}
                    {transactions.length === 0 && <tr><td colSpan={5}>No transactions yet.</td></tr>}
                    </tbody>
                </table>
            </section>

            <section>
                <h2>Ledger</h2>
                <table>
                    <thead>
                    <tr><th>Date</th><th>Type</th><th>Amount</th><th>Balance after</th></tr>
                    </thead>
                    <tbody>
                    {ledger.map((l) => (
                        <tr key={l.entryId}>
                            <td>{new Date(l.createdAt).toLocaleString()}</td>
                            <td>{l.entryType}</td>
                            <td>{l.amount}</td>
                            <td>{l.balanceAfter}</td>
                        </tr>
                    ))}
                    {ledger.length === 0 && <tr><td colSpan={4}>No ledger entries yet.</td></tr>}
                    </tbody>
                </table>
            </section>
        </div>
    )
}