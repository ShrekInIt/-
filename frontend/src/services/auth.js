import {authRequest, refreshAccessToken, setAccessToken} from './api.js';

export const authApi = {
    teams: (signal) => authRequest('/teams', {signal}),
    async login(login, password) {
        const tokens = await authRequest('/login', {method: 'POST', body: JSON.stringify({login, password})});
        setAccessToken(tokens.accessToken);
        return tokens;
    },
    signup: (data) => authRequest('/signup', {method: 'POST', body: JSON.stringify(data)}),
    whoami: (signal) => authRequest('/whoami', {signal}, {withToken: true}),
    // Восстанавливает сессию после перезагрузки страницы по refresh-cookie.
    restore: () => refreshAccessToken(),
    async logout() {
        try {
            await authRequest('/logout', {method: 'POST'});
        } finally {
            setAccessToken(null);
        }
    },
};
