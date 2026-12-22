import {createContext, useCallback, useContext, useEffect, useMemo, useState} from 'react';
import {setUnauthorizedHandler} from '../services/api.js';
import {authApi} from '../services/auth.js';

const guest = {status: 'guest', user: null};
const AuthContext = createContext({...guest, isAdmin: false});

export function AuthProvider({children}) {
    const [state, setState] = useState({status: 'loading', user: null});

    const loadUser = useCallback(async () => {
        const user = await authApi.whoami();
        setState({status: 'ready', user});
        return user;
    }, []);

    useEffect(() => {
        setUnauthorizedHandler(() => setState(guest));
        let active = true;
        authApi.restore()
            .then(() => authApi.whoami())
            .then((user) => active && setState({status: 'ready', user}))
            .catch(() => active && setState(guest));
        return () => {
            active = false;
            setUnauthorizedHandler(null);
        };
    }, []);

    const value = useMemo(() => ({
        ...state,
        isAdmin: !!state.user?.roles?.includes('ADMIN'),
        async login(login, password) {
            await authApi.login(login, password);
            return loadUser();
        },
        async signup(data) {
            await authApi.signup(data);
            await authApi.login(data.login, data.password);
            return loadUser();
        },
        async logout() {
            try {
                await authApi.logout();
            } finally {
                setState(guest);
            }
        },
        reload: loadUser,
    }), [state, loadUser]);

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
    return useContext(AuthContext);
}
