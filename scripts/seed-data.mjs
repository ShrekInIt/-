const args = process.argv.slice(2);
const option = (name, fallback) => {
    const index = args.indexOf(name);
    return index >= 0 ? args[index + 1] : fallback;
};
const count = Number(option('--count', '100'));
const base = option('--base-url', 'http://localhost:8090/api/v1').replace(/\/$/, '');
if (!Number.isInteger(count) || count < 1 || count > 10000) {
    throw new Error('--count должен быть целым числом от 1 до 10000.');
}

async function create(path, data) {
    const response = await fetch(`${base}/${path}`, {
        method: 'POST', headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(data), signal: AbortSignal.timeout(15000),
    });
    if (!response.ok) throw new Error(`${path}: HTTP ${response.status}: ${await response.text()}`);
    return response.json();
}

const tag = new Date().toISOString().replaceAll(':', '-');
const project = await create('projects', {
    name: `Тест пагинации ${tag}`, description: 'Сгенерированные данные для проверки больших списков', status: 'ACTIVE',
});
const team = await create('teams', {
    name: `Тестовая команда ${tag}`, description: 'Команда для проверки пагинации',
});
console.log('Созданы проект:', project.id, 'и команда:', team.id);
const dueDate = new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10);
for (let index = 0; index < count; index++) {
    await create('tasks', {
        title: `Тестовая задача ${String(index + 1).padStart(5, '0')}`,
        description: `Запись ${index + 1} из ${count} для проверки пагинации`,
        status: ['TODO', 'IN_PROGRESS', 'DONE', 'BLOCKED'][index % 4],
        priority: ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'][index % 4],
        dueDate, projectId: project.id, teamId: team.id,
    });
    if ((index + 1) % 100 === 0) console.log(`Создано ${index + 1} / ${count}`);
}
console.log(`Готово: ${count} задач. Фильтр projectId=${project.id}`);
