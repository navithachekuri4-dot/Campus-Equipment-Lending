"""After Maven package, run python verify.py. Uses only the Python standard library."""
from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import Popen
from urllib.request import Request, build_opener, ProxyHandler
from urllib.error import HTTPError, URLError
from contextlib import contextmanager
import json
import time
import socket

jar = next(Path("target").resolve().glob("*.jar"))
client = build_opener(ProxyHandler({}))
with socket.socket() as sock:
    sock.bind(("127.0.0.1", 0))
    port = sock.getsockname()[1]
base = f"http://127.0.0.1:{port}/api/"
checks = 0


@contextmanager
def running(folder):
    with open("target/verify.log", "a") as log:
        proc = Popen(["java", "-jar", str(jar), "--server.address=127.0.0.1",
                      f"--server.port={port}", "--spring.profiles.active=default",
                      "--spring.datasource.url=jdbc:h2:file:./testdesk"],
                     cwd=folder, stdout=log, stderr=log)
        try:
            for _ in range(120):
                if proc.poll() is not None:
                    raise RuntimeError("Startup failed. See target/verify.log")
                try:
                    client.open(base + "profiles", timeout=3).close()
                    break
                except URLError:
                    time.sleep(0.5)
            else:
                raise TimeoutError("Check target/verify.log")
            yield
        finally:
            proc.terminate()
            proc.wait(timeout=30)


def call(method, path, expected=200, body=None):
    global checks
    data = body if isinstance(body, bytes) else json.dumps(body).encode() if body is not None else None
    req = Request(base + path, data, {"Content-Type": "application/json"}, method=method)
    try:
        response = client.open(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read()
        assert response.status == expected, (method, path, response.status, raw)
        print(method, path, expected)
        checks += 1
        result = json.loads(raw)
        if expected >= 400:
            assert result["status"] == expected and result["message"]
            assert result["path"] == "/api/" + path.split("?")[0]
            assert isinstance(result["errors"], dict)
            if expected == 400 and not isinstance(body, bytes):
                assert result["errors"], result
        return result


def get(path):
    result = call("GET", path)
    if "content" in result:
        assert result["page"] == 0 and result["size"] == 10
        assert result["first"] and result["last"]
        assert result["totalElements"] == len(result["content"])
        assert result["totalPages"] == int(bool(result["content"]))
        return result["content"]
    return result


with TemporaryDirectory() as folder:
    with running(folder):
        profile = dict(name="Media Lab Lending Desk", email="media-desk@example.test",
                       summary="Camera and audio equipment", tags=["media"])
        desk = call("POST", "profiles", 201, profile)
        owner = desk["id"]
        by_owner = f"listings/by-owner/{owner}"
        assert get(by_owner) == []
        item = dict(name="Camera CAM-014", ownerId=owner, tags=["camera"],
                    description="Mirrorless camera kit with battery and bag")
        camera = call("POST", "listings", 201, item)
        assert get(by_owner) == [camera]
        call("POST", "profiles", 409, dict(profile, email=profile["email"].upper()))
        call("POST", "listings", 404, dict(item, ownerId=999))
        call("GET", "listings/by-owner/999", 404)
        results = {}
        for path, saved, original, field in [
            ("profiles", desk, profile, "summary"),
            ("listings", camera, item, "description")
        ]:
            single = f"{path}/{saved['id']}"
            assert saved == dict(original, id=saved["id"])
            assert get(path) == [saved] and get(single) == saved
            search = path + "/search?tag="
            assert get(search + saved["tags"][0].swapcase()) == [saved]
            assert get(search + saved["tags"][0][:3]) == []
            call("GET", search, 400)
            call("GET", path + "/999", 404)
            call("POST", path, 400, dict(original, name=" "))
            call("PUT", single, 400, {"name": "Only one field"})
            call("PATCH", single, 400, {"tags": None})
            call("PATCH", single, 400, {"tags": [" "]})
            for suffix in ["/0", "/abc", "?page=-1", "?size=0", "?size=101", "?page=bad",
                           "/search", "/search?tag=" + "a"*41]:
                call("GET", path + suffix, 400)
            for bad in [{"name":" x "}, {"name":123}, {field:"abcd "}, {field:"x"*1001},
                        {"tags":["a"]*11}, {"tags":[None]}, {"tags":["x"*41]}]:
                call("PATCH", single, 400, bad)
            call("POST", path, 400, b'{"name":')
            call("DELETE", single, 405)
            assert get(single) == saved
            assert call("PATCH", single, 200, {}) == saved
            assert call("PATCH", single, 200, {"tags":[]})["tags"] == []
            full = dict(original, name="Studio " + original["name"], tags=["AV", "av"])
            updated = call("PUT", single, 200, full)
            assert updated == dict(full, tags=["av"], id=saved["id"])
            change = {field: "Available at the editing suite"}
            patched = call("PATCH", single, 200, change)
            assert patched == dict(updated, **change)
            assert get(search + "Av") == [patched]
            results[single] = patched

        call("POST", "profiles", 400, dict(profile, email="invalid"))
        call("POST", "listings", 400, dict(item, ownerId=0))
        call("GET", "listings/by-owner/0", 400)
        second = call("POST", "profiles", 201, dict(profile, email="sound@example.test"))
        call("PATCH", f"profiles/{second['id']}", 409, {"email": profile["email"]})
        call("PATCH", single, 404, {"ownerId": 999})
        assert get(single) == patched
        moved = call("PATCH", single, 200, {"ownerId": second["id"]})
        assert moved == dict(patched, ownerId=second["id"])
        results[single] = moved
        assert get(by_owner) == []

        third = call("POST", "profiles", 201, dict(profile, email="third@example.test", tags=["camera"]))
        fourth = call("POST", "profiles", 201, dict(profile, email="fourth@example.test", tags=["camera"]))
        for i in range(2):
            call("POST", "listings", 201, dict(item, description="a"*1000))
        for route, total in [("profiles",4), ("listings",3), (by_owner,2),
                             ("profiles/search?tag=%20Camera%20",2), ("listings/search?tag=camera",2)]:
            prefix = route + ("&" if "?" in route else "?") + "size=1&page="
            ids = []
            for index in range(total + 1):
                result = call("GET", prefix + str(index))
                assert result["page"] == index and result["size"] == 1
                assert result["totalElements"] == result["totalPages"] == total
                assert result["first"] == (index == 0) and result["last"] == (index >= total-1)
                assert len(result["content"]) == int(index < total)
                ids.extend(row["id"] for row in result["content"])
            assert ids == sorted(set(ids))
        empty = call("GET", "profiles/search?tag=absent&page=5")
        assert empty["first"] and empty["last"] and empty["totalPages"] == 0

    print("Restarting against the same database")
    with running(folder):
        for path, expected in results.items():
            assert get(path) == expected
        assert get(f"listings/by-owner/{second['id']}") == [moved]
    print(f"PASS: {checks} HTTP checks including restart")
