import {useState} from 'react';
import {useAuth} from '../auth/AuthContext.jsx';
import {useRequest} from '../hooks/useRequest.js';
import {teamsApi} from '../services/teams.js';
import {roleLabels} from '../lib/permissions.js';
import {EmptyState, ErrorState, Loading, Pagination} from './UI.jsx';

export default function TeamMembers({teamId}) {
    const {user} = useAuth();
    const [page, setPage] = useState(0);
    const [size, setSize] = useState(10);
    const result = useRequest((signal) => teamsApi.members(teamId, {page, size}, signal), [teamId, page, size]);
    return <section className="panel">
        <div className="section-heading">
            <div><h2>Участники команды</h2>
                <p>Участники выбирают свободные задачи своей команды</p></div>
            <span className="count-pill">{result.data?.totalElements ?? '—'}</span></div>
        {result.loading ? <Loading/> : result.error ? <ErrorState error={result.error} retry={result.reload}/>
            : !result.data.content.length ? <EmptyState title="В команде пока нет участников"/>
                : <div className="table-scroll">
                    <table className="data-table">
                        <thead>
                        <tr>
                            <th>Участник</th>
                            <th>Роль</th>
                            <th>Статус</th>
                        </tr>
                        </thead>
                        <tbody>{result.data.content.map((member) => <tr key={member.id}>
                            <td><strong>{member.login}</strong>{member.id === user?.id &&
                                <span className="muted"> · это вы</span>}</td>
                            <td>{member.roles.map((role) => <span key={role}
                                                                  className={`badge role-${role.toLowerCase()}`}>{roleLabels[role] || role}</span>)}</td>
                            <td>{member.blocked ? 'Заблокирован' : 'Активен'}</td>
                        </tr>)}</tbody>
                    </table>
                </div>}
        {!result.loading && !result.error && <Pagination data={result.data} page={page} size={size}
                                                         onPage={setPage} onSize={(value) => {
            setSize(value);
            setPage(0);
        }}/>}
    </section>;
}
