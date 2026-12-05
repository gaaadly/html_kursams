
function Users({users}) {
    return (
        <div>
            {users.map(({ id, name, role, skills }) => (
                <div className="user-card border p-2 bg-amber-200" key={id}>
                    <h1>{name}</h1>
                    <p>{role}</p>
                    <div className="flex flex-row">
                        {skills.map((skill) => (
                            <p key={skill} className="w-25 bg-cyan-300 p-1 m-1">
                                {skill}
                            </p>
                        ))}
                    </div>
                </div>
            ))}
        </div>
    )
}

export default Users;
