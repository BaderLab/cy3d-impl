Cy3D 2.0 TODO List
------------------

- [x] Update to Java 17
- [ ] Re-familiarize myself with the codebase, while doing basic refactorings
- [ ] Port graphics library from jogl to lwjgl (the opencl layout app can be used as an example)
  - Keep existing rendering style? Or go straight to a new renderer?

Bugs and other TODOS

- [ ] Figure out why packages like `com.google.appengine.api` are being added to the Import-Package 
      section of the manifest file, even though they are not used anywhere in the codebase.

Features
--------

- [ ] Create an SDF renderer
- [ ] Node borders (cell shading?)
- [ ] Free camera
- [ ] In-world labels
- [ ] 2.5D network layout
- [ ] Cluster viewer?
