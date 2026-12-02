import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'

export default function Login() {
    const navigate = useNavigate()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const handleSubmit = async (e) => {
        e.preventDefault()
        setError('')
        setLoading(true)

        try {
            const result = await api('/api/auth/login', {
                method: 'POST',
                body: { email, password },
            })

            if (result.role === 'ADMIN') navigate('/admin')
            else navigate('/dashboard')
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    return (
        <form onSubmit={handleSubmit} style={{ maxWidth: 360 }}>
            <h2>Log in</h2>

            <div>
                <label htmlFor="email">Email</label>
                <input
                    id="email"
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="username"
                    required
                />
            </div>

            <div>
                <label htmlFor="password">Password</label>
                <input
                    id="password"
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                    required
                />
            </div>

            <button type="submit" disabled={loading}>
                {loading ? 'Logging in…' : 'Log in'}
            </button>

            {error && <p role="alert" style={{ color: 'crimson' }}>{error}</p>}

            <p>
                No account? <Link to="/register">Register</Link>
            </p>
        </form>
    )
}