function readCookie(name) {
    const m = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'))
    return m ? decodeURIComponent(m[1]) : null
}

async function csrfToken() {
    if (!readCookie('XSRF-TOKEN')) {
        await fetch('/api/auth/csrf', { credentials: 'include' })
    }
    return readCookie('XSRF-TOKEN')
}

export async function api(path, { method = 'GET', body, headers = {} } = {}) {
    const opts = { method, credentials: 'include', headers: { ...headers } }

    if (body !== undefined) {
        opts.headers['Content-Type'] = 'application/json'
        opts.body = JSON.stringify(body)
    }
    if (method !== 'GET') {
        opts.headers['X-XSRF-TOKEN'] = await csrfToken()
    }

    const res = await fetch(path, opts)
    const data = res.status === 204 ? null : await res.json().catch(() => null)

    if (!res.ok) {
        let message =
            data?.error ||
            (res.status === 401 ? 'Please log in.' :
                res.status === 403 ? 'You are not allowed to do that.' : 'Request failed')

        // Validation errors: append "field: message" details
        if (data?.fields) {
            message += ': ' + Object.entries(data.fields).map(([f, m]) => `${f} ${m}`).join('; ')
        }

        const err = new Error(message)
        err.status = res.status
        err.fields = data?.fields
        throw err
    }
    return data
}