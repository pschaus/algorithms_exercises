# Usage:
#   make inginious                       generate everything (stripped project, zips, INGInious tasks)
#   make inginious T=graphs              only the exercises of one package
#   make inginious T="graphs.Maze strings"  any mix of packages and package.Exercise
#   make test [T=...]                    run the JUnit tests (all, a package or exercises)
#   make check                           validate the generated course.yaml and task.yaml files
#   make all [T=...]                     test, generate, then check
#   make clean                           remove generated directories

T ?=
PYTHON ?= python3

# graphs -> graphs/*Test, graphs.Maze -> graphs/MazeTest
empty :=
space := $(empty) $(empty)
comma := ,
TEST_FILTER = $(subst $(space),$(comma),$(strip $(foreach t,$(T),$(if $(findstring .,$(t)),$(subst .,/,$(t))Test,$(t)/*Test))))

.PHONY: help all inginious test check clean

help:
	@sed -n '1,/^$$/p' Makefile | sed 's/^# \{0,1\}//'

all: test inginious check

inginious:
	$(PYTHON) process.py $(T)

test:
	mvn -q test $(if $(T),-Dtest='$(TEST_FILTER)')

check:
	@$(PYTHON) -c "import yaml, glob, sys; \
	files = ['inginious/course.yaml'] + sorted(glob.glob('inginious/*/task.yaml')); \
	[yaml.safe_load(open(f)) for f in files]; \
	print(f'{len(files)} YAML files OK')"

clean:
	rm -rf inginious stripped_project zips target
