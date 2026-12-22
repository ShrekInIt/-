import {useEffect, useRef, useState} from 'react';

export function useRequest(loader, dependencies = []) {
    const loaderRef = useRef(loader);
    loaderRef.current = loader;
    const [state, setState] = useState({data: null, loading: true, error: null});
    const [revision, setRevision] = useState(0);
    useEffect(() => {
        const controller = new AbortController();
        setState((previous) => ({...previous, loading: true, error: null}));
        Promise.resolve().then(() => loaderRef.current(controller.signal))
            .then((data) => {
                if (!controller.signal.aborted) setState({data, loading: false, error: null});
            })
            .catch((error) => {
                if (!controller.signal.aborted) setState({data: null, loading: false, error});
            });
        return () => controller.abort();
    }, [...dependencies, revision]);
    return {...state, reload: () => setRevision((value) => value + 1)};
}
