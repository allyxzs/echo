# ECHO — verificação local (testes + validadores + smoke headless)
.PHONY: verify test assets smoke dist run

verify: assets test smoke

assets:
	python3 tools/validate_assets.py
	python3 tools/validate_readme.py

test:
	./gradlew :core:test --no-daemon

smoke:
	./gradlew :desktop:compileJava --no-daemon -q
	java -cp "desktop/build/classes/java/main:core/build/classes/java/main:$$(find ~/.gradle/caches -name 'gdx-1.12.1.jar' | head -1)" com.echo.desktop.DesktopLauncher --smoke

dist:
	./gradlew :desktop:dist --no-daemon

run:
	./gradlew desktop:run
