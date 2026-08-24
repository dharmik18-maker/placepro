function renderAdminNavbar(activePage) {
    return `
        <div class="navbar">
            <h1>🎓 PlacePro Admin</h1>
            <div>
                <a href="dashboard.html" class="${activePage === 'dashboard' ? 'active' : ''}">Dashboard</a>
                <a href="students.html" class="${activePage === 'students' ? 'active' : ''}">Students</a>
                <a href="companies.html" class="${activePage === 'companies' ? 'active' : ''}">Companies</a>
                <a href="jobs.html" class="${activePage === 'jobs' ? 'active' : ''}">Jobs</a>
                <a href="applications.html" class="${activePage === 'applications' ? 'active' : ''}">Applications</a>
                <a href="#" onclick="logout()">Logout</a>
            </div>
        </div>
    `;
}