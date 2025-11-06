This folder contains the workspace copies of the files modified during the avatar/registration work.

Purpose:
- Provide a ready-to-commit set of changed files you can inspect and apply in your local git repository.

How to use:
1. Inspect the files below and verify they match your intended changes.
2. From your local clone of the project run:

   # backup current files first
   git checkout -b reconcile/avatar-register-fix-backup
   # copy files from this folder into your project (overwrite existing ones)
   # then add/commit locally
   git add <files>
   git commit -m "chore: apply reconcile/avatar-register-fix changes"

3. Run `mvn -DskipTests package` and deploy the WAR to test.

Files included:
- src/main/java/com/labequipment/servlet/RegisterServlet.java
- src/main/java/com/labequipment/dao/UserDAO.java
- src/main/java/com/labequipment/model/User.java
- src/main/webapp/WEB-INF/jsp/register.jsp
- src/main/webapp/WEB-INF/jsp/user/profile.jsp
- src/main/webapp/WEB-INF/jsp/admin/avatar_review.jsp
- database/add_user_profile_fields.sql

Note: Database migration scripts are available in this folder. You must run the following on your MySQL instance BEFORE deploying these code changes if the `users` table lacks these columns:

- `database/add_avatar_fields.sql` (adds avatar_path, avatar_status, avatar_review_by, avatar_review_time)
- `database/add_user_profile_fields.sql` (adds `nickname` and `subscribe_announce` with unique index)

Run them in your MySQL client (or apply via your migration tooling) to avoid SQL errors when inserting the new fields.
