function renderNavbar(activePage) {
    return `
        <div class="navbar">
            <h1>🎓 PlacePro</h1>
            <div>
                <a href="dashboard.html" class="${activePage === 'dashboard' ? 'active' : ''}">Dashboard</a>
                <a href="jobs.html" class="${activePage === 'jobs' ? 'active' : ''}">Jobs</a>
                <a href="applications.html" class="${activePage === 'applications' ? 'active' : ''}">Applications</a>
                <a href="profile.html" class="${activePage === 'profile' ? 'active' : ''}">Profile</a>
                <a href="projects.html" class="${activePage === 'projects' ? 'active' : ''}">Projects</a>
                <a href="#" onclick="logout()">Logout</a>
            </div>
        </div>
    `;
}