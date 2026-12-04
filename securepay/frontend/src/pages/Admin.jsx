import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

// IMPORTANT: these must match the values in your AccountStatus.java enum exactly.
// Your earlier test got a 400 with "BLOCKED", so check the file and edit this list.
const STATUSES = ['ACTIVE', 'LOCKED']

export default function Admin() {
    const navigate = useNavigate()
    const [admin, setAdmin] = useState(null)
    const [users, setUsers] = useState([])
    const [page, setPage] = useState(0)
    const [totalPages, setTotalPages] = useState(0)
    const [totalUsers, setTotalUsers] = useState(0)
    const [filter, setFilter] = useState('')
    const [error, setError] = useState('')

    const handleError = (err) => {
        if (err.status === 401) navigate('/login')
        else setError(err.message)
    }

    const loadUsers = async (p) => {
        const data = await api(`/api/admin/users?page=${p}&size=10`)
        setUsers(data.items)
        setTotalPages(data.totalPages)
        setTotalUsers(data.totalItems)
    }

    useEffect(() => {
        api('/api/auth/me')
            .then((me) => {
                if (me.role !== 'ADMIN') {
                    navigate('/dashboard') // usability only; the API itself returns 403 to customers
                    return
                }
                setAdmin(me)
            })
            .catch(handleError)
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [])

    useEffect(() => {
        if (admin) loadUsers(page).catch(handleError)
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [admin, page])

    const changeStatus = async (userId, status) => {
        setError('')
        try {
            await api(`/api/admin/users/${userId}/status`, { method: 'PATCH', body: { status } })
            await loadUsers(page)
        } catch (err) {
            handleError(err)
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

    if (!admin) return <p>{error || 'Loading…'}</p>

    const visible = users.filter((u) => u.email.toLowerCase().includes(filter.trim().toLowerCase()))

    return (
        <div style={{ maxWidth: 900, margin: '0 auto', padding: 16 }}>
            <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h1>SecurePay Admin</h1>
                <button onClick={handleLogout}>Log out</button>
            </header>

            <p>Signed in as <strong>{admin.email}</strong></p>

            {error && <p role="alert" style={{ color: 'crimson' }}>{error}</p>}

            <section>
                <h2>Overview</h2>
                <p>Total registered users: <strong>{totalUsers}</strong></p>
            </section>

            <section>
                <h2>User management</h2>
                <input
                    placeholder="Filter by email (this page)"
                    value={filter}
                    onChange={(e) => setFilter(e.target.value)}
                />

                <table>
                    <thead>
                    <tr><th>Email</th><th>Role</th><th>Status</th><th>Change status</th></tr>
                    </thead>
                    <tbody>
                    {visible.map((u) => (
                        <tr key={u.id}>
                            <td>{u.email}</td>
                            <td>{u.role}</td>
                            <td>{u.accountStatus}</td>
                            <td>
                                <select
                                    value={u.accountStatus}
                                    disabled={u.email === admin.email} // the server also forbids this
                                    onChange={(e) => changeStatus(u.id, e.target.value)}
                                >
                                    {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
                                </select>
                            </td>
                        </tr>
                    ))}
                    {visible.length === 0 && <tr><td colSpan={4}>No users found.</td></tr>}
                    </tbody>
                </table>

                <button onClick={() => setPage((p) => p - 1)} disabled={page === 0}>Prev</button>
                <span> Page {page + 1} of {Math.max(totalPages, 1)} </span>
                <button onClick={() => setPage((p) => p + 1)} disabled={page + 1 >= totalPages}>Next</button>
            </section>
        </div>
    )
}