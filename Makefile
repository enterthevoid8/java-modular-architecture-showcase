.PHONY: compile test demo shell clean

compile:
	./scripts/compile.sh

test:
	./scripts/test.sh

demo:
	./scripts/run.sh demo

shell:
	./scripts/run.sh shell

clean:
	rm -rf build
