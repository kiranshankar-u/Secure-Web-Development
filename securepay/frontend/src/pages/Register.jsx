import { useState } from 'react'
import { Link } from 'react-router-dom'

export default function Register() {
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')
    const [error, setError] = useState('')

    const handleSubmit = (e) => {
        e.preventDefault()
        setError('')

        if (password.length < 12) {
            setError('Password must be at least 12 characters.')
            return
        }
        if (password !== confirmPassword) {
            setError('Passwords do not match.')
            return
        }

        console.log('Registration submitted for:', email)
    }

    return (
        <form onSubmit={handleSubmit} style={{ maxWidth: 360 }}>
            <h2>Register</h2>

            <div>
                <label htmlFor="email">Email</label>
                <input
                    id="email"
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="username"
                    maxLength={255}
                    required
                />
            </div>

            <div>
                <label htmlFor="password">Password (12 to 72 characters)</label>
                <input
                    id="password"
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="new-password"
                    minLength={12}
                    maxLength={72}
                    required
                />
            </div>

            <div>
                <label htmlFor="confirmPassword">Confirm password</label>
                <input
                    id="confirmPassword"
                    type="password"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    autoComplete="new-password"
                    required
                />
            </div>

            <button type="submit">Create account</button>

            {error && <p role="alert" style={{ color: 'crimson' }}>{error}</p>}

            <p>
                Already have an account? <Link to="/login">Log in</Link>
            </p>
        </form>
    )
}