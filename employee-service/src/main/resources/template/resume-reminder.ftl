<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <title>Resume Update Reminder</title>
  <style>
    body {
      margin: 0;
      padding: 0;
      background-color: #f4f4f4;
      font-family: Arial, sans-serif;
      color: #333333;
    }

    .email-container {
      max-width: 600px;
      margin: 30px auto;
      background-color: #ffffff;
      padding: 30px;
      border-radius: 8px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    h2 {
      color: #2c3e50;
      font-size: 20px;
      margin-bottom: 20px;
    }

    p {
      line-height: 1.6;
      margin-bottom: 15px;
    }

    .highlight {
      font-weight: bold;
      color: #2563eb;
    }

    .button {
      display: inline-block;
      margin: 15px 0;
      padding: 12px 24px;
      background-color: #2563eb;
      color: #ffffff !important;
      text-decoration: none;
      border-radius: 6px;
      font-weight: bold;
    }

    .note {
      color: green;
      font-style: italic;
    }

    .footer {
      text-align: center;
      font-size: 12px;
      color: #888888;
      margin-top: 30px;
    }

    a.sample-link {
      color: #2563eb;
      font-weight: bold;
      text-decoration: none;
    }
  </style>
</head>
<body>
  <div class="email-container">
    <h2>Resume Update Reminder</h2>

    <p>Hi Team,</p>

    <p>
      It’s time to check your <span class="highlight">RESUME</span> and do the necessary updates
      (<em>update total & relevant years of experience, new projects, skills/certifications to be added</em>).
    </p>

   <p>
   This activity needs to be completed <strong>latest by ${completionDate} EOD</strong>.
   </p>


    <p>
      Please find the new resume template attached.<br>
      (<em>Just check whether your resume is as per the attached format</em>)
    </p>

      <p>
          📄 <strong>Sample Resume Template:</strong><br>
         <a href="https://skill-portal.inadev.net/api/employee/sample-resume-url"
                     target="_blank" style="color: #2563eb; font-weight: bold;">📁 Sample Template</a>
               </p>

    <p>
      🔗 <strong>Resume Upload Link:</strong><br>
      <a href="https://skill-portal-auth.inadev.net/" class="button" target="_blank">📁 Upload Resume</a>
    </p>

    <p>
      Once you’ve updated your resume using the new template, kindly upload it using the same link.
    </p>

    <p class="note">
      Note: Please do confirm me over mail/chat once the necessary updates are done.
    </p>

    <p><strong>For any queries, please connect with Subhojyoti Sinha [subhojyoti.sinha@inadev.com].</strong></p>

    <p>Thanks and Regards,<br><strong>Skill Portal Team</strong></p>
  </div>

  <div class="footer">
    &copy; 2025 Inadev Skill Portal
  </div>
</body>
</html>
