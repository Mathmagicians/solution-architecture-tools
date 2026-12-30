package dk.mathmagicians.archie.atlassian;

import dk.mathmagicians.archie.Archie;
import dk.mathmagicians.archie.Refused;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/// A site of Atlassian Cloud, asked over HTTP with the account and its API token. A path starts at
/// the product, `/wiki/api/v2/pages/1`, and is asked of the gateway under the cloud id of the site,
/// as a token with scopes is. An answer is JSON, read.
interface Site {

    ObjectMapper JSON = new ObjectMapper();

    /// the methods JSON is sent with
    String POST = "POST";

    String PUT = "PUT";

    /// What the site answers a GET of the path.
    JsonNode get(String path);

    /// What the site answers the JSON sent with the method, POST or PUT, to the path.
    JsonNode send(String method, String path, Object body);

    /// What the site answers a file put as an attachment, with a comment where one is given.
    JsonNode attach(String path, String name, byte[] file, String type, String comment);

    /// The text or the number an answer holds at a place, empty where it holds none.
    static String text(JsonNode at) {
        return at.isMissingNode() || at.isNull() ? "" : at.asString();
    }

    /// A host without the slashes it ends with: a path is added to it.
    static String bare(String host) {
        return host.replaceAll("/+$", "");
    }

    /// The site of the host over HTTP. The cloud id is asked of the host where none is given.
    static Site of(String product, String host, String user, String token, String cloudId) {
        return new OverHttp(product, host, user, token, cloudId);
    }

    final class OverHttp implements Site {

        /// where the path of a product starts at the gateway
        private static final String EX = "/ex/";

        private static final String GATEWAY = "https://api.atlassian.com" + EX + "%s/%s";
        private static final String AS_JSON = "application/json";
        private static final String TENANT = "/_edge/tenant_info";
        private static final String FAILED = "%s %s failed, %d: %s";
        private static final String MAY_NOT =
                "%s %s is refused, %d: the token may not do this. The scopes a token needs are"
                        + " listed in example/.archie.sample of the tool, and the account needs"
                        + " the right in the site: %s";
        private static final String NO_ANSWER = "%s %s got no answer: %s";
        private static final String NO_CLOUD_ID = "%s names no cloudId";

        private final HttpClient http = HttpClient.newHttpClient();
        private final String product;
        private final String host;
        private final String basic;
        private String gateway;

        OverHttp(String product, String host, String user, String token, String cloudId) {
            this.product = product;
            this.host = bare(host);
            this.basic =
                    "Basic "
                            + Base64.getEncoder()
                                    .encodeToString(
                                            (user + ":" + token).getBytes(StandardCharsets.UTF_8));
            if (cloudId != null && !cloudId.isBlank()) {
                gateway = GATEWAY.formatted(product, cloudId.strip());
            }
        }

        @Override
        public JsonNode get(String path) {
            return JSON.readTree(answer(request(url(path)).GET().build()));
        }

        @Override
        public JsonNode send(String method, String path, Object body) {
            String answer =
                    answer(
                            request(url(path))
                                    .header(Archie.CONTENT_TYPE, AS_JSON)
                                    .method(
                                            method,
                                            HttpRequest.BodyPublishers.ofString(
                                                    JSON.writeValueAsString(body)))
                                    .build());
            return JSON.readTree(answer.isBlank() ? "{}" : answer);
        }

        @Override
        public JsonNode attach(String path, String name, byte[] file, String type, String comment) {
            String boundary = Archie.NAME + Long.toHexString(System.nanoTime());
            ByteArrayOutputStream form = new ByteArrayOutputStream();
            if (comment != null) {
                form.writeBytes(field(boundary, "comment", comment));
            }
            form.writeBytes(field(boundary, "minorEdit", String.valueOf(true)));
            form.writeBytes(
                    ("--%s\r\nContent-Disposition: form-data; name=\"file\"; filename=\"%s\"\r\n"
                                    + "Content-Type: %s\r\n\r\n")
                            .formatted(boundary, name, type)
                            .getBytes(StandardCharsets.UTF_8));
            form.writeBytes(file);
            form.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            String answer =
                    answer(
                            request(url(path))
                                    .header(
                                            Archie.CONTENT_TYPE,
                                            "multipart/form-data; boundary=" + boundary)
                                    // an upload of a form is taken without the check of a browser
                                    .header("X-Atlassian-Token", "nocheck")
                                    .PUT(HttpRequest.BodyPublishers.ofByteArray(form.toByteArray()))
                                    .build());
            return JSON.readTree(answer.isBlank() ? "{}" : answer);
        }

        private static byte[] field(String boundary, String name, String value) {
            return "--%s\r\nContent-Disposition: form-data; name=\"%s\"\r\n\r\n%s\r\n"
                    .formatted(boundary, name, value)
                    .getBytes(StandardCharsets.UTF_8);
        }

        /// A path as the link to the next part of an answer gives it starts at the gateway.
        private String url(String path) {
            if (gateway == null) {
                String tenant = host + TENANT;
                String cloudId =
                        text(
                                JSON.readTree(
                                                answer(
                                                        HttpRequest.newBuilder(URI.create(tenant))
                                                                .GET()
                                                                .build()))
                                        .path("cloudId"));
                if (cloudId.isEmpty()) {
                    throw new Refused(NO_CLOUD_ID, tenant);
                }
                gateway = GATEWAY.formatted(product, cloudId);
            }
            String fromTheGateway = EX + product + "/";
            return path.startsWith(fromTheGateway)
                    ? gateway.substring(0, gateway.indexOf(EX)) + path
                    : gateway + path;
        }

        private HttpRequest.Builder request(String url) {
            return HttpRequest.newBuilder(URI.create(url))
                    .header("Accept", AS_JSON)
                    .header("Authorization", basic);
        }

        private String answer(HttpRequest request) {
            try {
                HttpResponse<String> answer =
                        http.send(request, HttpResponse.BodyHandlers.ofString());
                int status = answer.statusCode();
                if (status == 401 || status == 403) {
                    throw new Refused(
                            MAY_NOT, request.method(), request.uri(), status, answer.body());
                }
                if (status >= 300) {
                    throw new Refused(
                            FAILED, request.method(), request.uri(), status, answer.body());
                }
                return answer.body();
            } catch (IOException e) {
                throw new Refused(NO_ANSWER, request.method(), request.uri(), e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new Refused(NO_ANSWER, request.method(), request.uri(), Refused.INTERRUPTED);
            }
        }
    }
}
