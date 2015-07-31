#!/bin/bash
if [ $1 == "en" ]; then
	git checkout ./android/assets/data
else
	cp -af ./extralangs/$1/* ./android/assets/data/
fi
