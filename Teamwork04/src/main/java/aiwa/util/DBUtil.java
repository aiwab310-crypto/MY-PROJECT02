package aiwa.util;

import java.io.File;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;

/**
 * SQLite データベースファイルの場所を決めるクラス。
 *
 * Eclipse + Tomcat で実行すると、アプリは
 *   {workspace}/.metadata/.plugins/org.eclipse.wst.server.core/tmpN/wtpwebapps/Teamwork04/
 * にコピーされて動くため、getRealPath() はそのコピーの roomia.db を指してしまう。
 * そうすると登録したデータが src 側の roomia.db（DB Browser で開くファイル）に入らない。
 *
 * また、このプロジェクトはワークスペース（C:\pleiades\...\workspace）の外
 * （C:\Users\...\b-0310-new\java\Teamwork04）にあるため、
 * 「ワークスペース/プロジェクト名」では元ファイルが見つからない。
 * そこで Eclipse が記録しているプロジェクトの実際の場所
 *   {workspace}/.metadata/.plugins/org.eclipse.core.resources/.projects/{プロジェクト}/.location
 * を読んで src 側の roomia.db を探す。
 *
 * 決める順番:
 *   1. システムプロパティ -Droomia.db.path=... が指定されていればそれを使う
 *   2. Eclipse の .location に書かれたプロジェクトの場所/src/main/webapp/WEB-INF/roomia.db
 *   3. {workspace}/{プロジェクト}/src/main/webapp/WEB-INF/roomia.db
 *   4. 見つからなければ従来どおり getRealPath("WEB-INF/roomia.db")
 */
public class DBUtil {

	private static final String DB_FILE = "WEB-INF/roomia.db";

	private static final String SERVER_META = "/.metadata/.plugins/org.eclipse.wst.server.core/";

	private static volatile String cachedPath;

	public static String getDbPath(ServletContext context) {

		String path = cachedPath;
		if (path == null) {
			path = resolve(context);
			cachedPath = path;
			System.out.println("[DBUtil] SQLite DB: " + path);
		}
		return path;
	}

	private static String resolve(ServletContext context) {

		String override = System.getProperty("roomia.db.path");
		if (override != null && new File(override).isFile()) {
			return override;
		}

		String realPath = context.getRealPath(DB_FILE);

		File sourceDb = findEclipseSourceDb(context, realPath);
		if (sourceDb != null) {
			return sourceDb.getAbsolutePath();
		}

		System.out.println("[DBUtil] WARNING: src の roomia.db が見つからないため、"
				+ "デプロイ先のコピーを使います（DB Browser の src ファイルには反映されません）");
		return realPath;
	}

	/** wtpwebapps のコピーから動いているとき、元の（src 側の）DB ファイルを探す */
	private static File findEclipseSourceDb(ServletContext context, String realPath) {

		if (realPath == null) {
			return null;
		}

		String normalized = realPath.replace('\\', '/');
		int metaIndex = normalized.indexOf(SERVER_META);

		if (metaIndex < 0 || !normalized.contains("/wtpwebapps/")) {
			return null;
		}

		File workspace = new File(normalized.substring(0, metaIndex));

		// コンテキストルート（/Teamwork04）= Eclipse のプロジェクト名
		String project = context.getContextPath().replaceFirst("^/", "");
		if (project.isEmpty()) {
			return null;
		}

		// ワークスペース外にあるプロジェクトの場所（.location に記録されている）
		File projectDir = readProjectLocation(workspace, project);

		// ワークスペース直下にあるプロジェクト
		if (projectDir == null) {
			projectDir = new File(workspace, project);
		}

		File sourceDb = new File(projectDir, "src/main/webapp/" + DB_FILE);
		return sourceDb.isFile() ? sourceDb : null;
	}

	/**
	 * Eclipse の .location ファイル（バイナリ）から "URI//file:/C:/..." を取り出す。
	 * 読めなければ null。
	 */
	private static File readProjectLocation(File workspace, String project) {

		File location = new File(workspace,
				".metadata/.plugins/org.eclipse.core.resources/.projects/"
						+ project + "/.location");

		if (!location.isFile()) {
			return null;
		}

		try {
			String text = new String(Files.readAllBytes(location.toPath()),
					StandardCharsets.UTF_8);

			Matcher m = Pattern.compile("URI//(file:[^\\x00]+)").matcher(text);
			if (m.find()) {
				File dir = new File(new URI(m.group(1)));
				return dir.isDirectory() ? dir : null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}
