function renderCompanyNavbar(activePage) {
    return `
        <div class="navbar">
            <h1>🎓 PlacePro</h1>
            <div>
                <a href="dashboard.html" class="${activePage === 'dashboard' ? 'active' : ''}">Dashboard</a>
                <a href="my-jobs.html" class="${activePage === 'my-jobs' ? 'active' : ''}">My Jobs</a>
                <a href="create-job.html" class="${activePage === 'create-job' ? 'active' : ''}">Post Job</a>
                <a href="profile.html" class="${activePage === 'profile' ? 'active' : ''}">Company Profile</a>
                <a href="#" onclick="logout()">Logout</a>
            </div>
        </div>
    `;
}