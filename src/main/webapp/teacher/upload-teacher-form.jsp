<%--
  Created by IntelliJ IDEA.
  User: oswin902
  Date: 2025/12/02
  Time: 12:00
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>

    <head>
        <title>Upload Teachers</title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <div id="wrapper">
            <div id="header">
                <h2>Teacher Management</h2>
                <div class="nav-links">
                    <a href="/student">Student</a> |
                    <a href="/teacher">Teacher</a> |
                    <a href="/course">Course</a> |
                    <a href="/clazz">Clazz</a>
                </div>
            </div>
        </div>

        <div id="container">
            <h3>Upload Teachers (CSV)</h3>
            <form action="/teacher?command=UPLOAD" method="POST" enctype="multipart/form-data">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="file">CSV File:</label></td>
                        <td><input type="file" id="file" name="file" accept=".csv"/></td>
                    </tr>
                    <tr>
                        <td><label></label></td>
                        <td><input type="submit" value="Upload" class="save"/></td>
                    </tr>
                    </tbody>
                </table>
            </form>

            <div style="clear: both;"></div>
            <div style="margin-top: 20px; padding: 10px; background: #f0f0f0; border-radius: 5px;">
                <h4>CSV Format:</h4>
                <pre>fullname,email
Zhang Wei,zhangwei@school.com
Li Ming,liming@school.com</pre>
            </div>
            <P>
                <a href="/teacher">Back to List</a>
            </P>
        </div>
    </body>

</html>
