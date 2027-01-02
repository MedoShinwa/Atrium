; The Windows installer. Build with:  makensis -DVERSION=1.0.0 -DEXE=path\Atrium.exe -DAUTOPSY=path\Autopsy.exe -DLICENCES=path\licences.md -DOUT=path\setup.exe atrium.nsi
Unicode true
SetCompressor /SOLID lzma
!include "MUI2.nsh"
!include "x64.nsh"
!include "WinVer.nsh"
!include "FileFunc.nsh"
!include "LogicLib.nsh"
!insertmacro GetParent
!insertmacro GetParameters
!insertmacro GetOptions

Name "Atrium"
OutFile "${OUT}"
InstallDir "$LOCALAPPDATA\Programs\Atrium"
InstallDirRegKey HKCU "Software\Atrium" "Folder"
RequestExecutionLevel user
ManifestDPIAware true
BrandingText "Atrium ${VERSION}"
VIProductVersion "${VERSION}.0"
VIAddVersionKey "ProductName" "Atrium"
VIAddVersionKey "FileDescription" "Atrium setup"
VIAddVersionKey "FileVersion" "${VERSION}"
VIAddVersionKey "LegalCopyright" ""

!define MUI_ICON "..\icons\Atrium.ico"
!define MUI_UNICON "..\icons\Atrium.ico"
!define MUI_WELCOMEFINISHPAGE_BITMAP "side.bmp"
!define MUI_UNWELCOMEFINISHPAGE_BITMAP "side.bmp"
!define MUI_ABORTWARNING
!define MUI_WELCOMEPAGE_TITLE "Atrium ${VERSION}"
!define MUI_WELCOMEPAGE_TEXT "Atrium keeps your notes as plain Markdown files in folders of your choice.$\r$\n$\r$\nIt is installed for you only and needs no administrator."
!define MUI_FINISHPAGE_RUN "$INSTDIR\Atrium.exe"
!define MUI_FINISHPAGE_RUN_TEXT "Open Atrium"
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_COMPONENTS
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "English"

!define GONE "Software\Microsoft\Windows\CurrentVersion\Uninstall\Atrium"

; Asks an open Atrium to close; it saves everything first.
!macro CloseApp un
Function ${un}CloseApp
  StrCpy $1 0
  again:
    FindWindow $0 "AtriumWindow"
    ${If} $0 = 0
      FindWindow $0 "SanguineWindow"
    ${EndIf}
    IntCmp $0 0 done
    IntCmp $1 20 stuck
    SendMessage $0 16 0 0 /TIMEOUT=3000
    Sleep 250
    IntOp $1 $1 + 1
    Goto again
  stuck:
    MessageBox MB_RETRYCANCEL|MB_ICONEXCLAMATION "Atrium is still open. Please close it, then choose Retry." /SD IDCANCEL IDRETRY reset
    Abort "Atrium is still open."
  reset:
    StrCpy $1 0
    Goto again
  done:
  ; Its window is gone, but the program may still be saving.
  StrCpy $1 0
  held:
    ${If} ${FileExists} "$INSTDIR\Atrium.exe"
    ${AndIf} $1 < 80
      ClearErrors
      FileOpen $2 "$INSTDIR\Atrium.exe" a
      ${If} ${Errors}
        Sleep 150
        IntOp $1 $1 + 1
        Goto held
      ${EndIf}
      FileClose $2
    ${EndIf}
  ; The search engine beside it ends together with Atrium, but takes a moment for it.
  StrCpy $1 0
  gone:
    ${If} ${FileExists} "$INSTDIR\Autopsy.exe"
    ${AndIf} $1 < 20
      Delete "$INSTDIR\Autopsy.exe"
      Sleep 150
      IntOp $1 $1 + 1
      Goto gone
    ${EndIf}
FunctionEnd
!macroend
!insertmacro CloseApp ""
!insertmacro CloseApp "un."

Function .onInit
  ${IfNot} ${RunningX64}
    MessageBox MB_OK|MB_ICONSTOP "Atrium needs a 64-bit Windows." /SD IDOK
    Abort
  ${EndIf}
  ${IfNot} ${AtLeastWin10}
    MessageBox MB_OK|MB_ICONSTOP "Atrium needs Windows 10 or newer." /SD IDOK
    Abort
  ${EndIf}
  InitPluginsDir
  ; Next to where Sanguine is, unless a folder was given or Atrium has one already.
  ${If} $INSTDIR == "$LOCALAPPDATA\Programs\Atrium"
    ReadRegStr $2 HKCU "Software\Sanguine" "Folder"
    ${If} $2 != ""
      ${GetParent} "$2" $3
      ${If} $3 != ""
        StrCpy $INSTDIR "$3\Atrium"
      ${EndIf}
    ${EndIf}
  ${EndIf}
FunctionEnd

; When Atrium updates itself, this runs without a window and opens the new version at the end.
Function .onInstSuccess
  ${GetParameters} $1
  ClearErrors
  ${GetOptions} $1 "/reopen" $2
  ${IfNot} ${Errors}
    Exec '"$INSTDIR\Atrium.exe" --updated'
  ${EndIf}
FunctionEnd

; Atrium was called Sanguine before. Its program goes; its settings stay where they are, and Atrium
; copies them when it starts for the first time.
Section "-Before" Before
  Call CloseApp
  ReadRegStr $2 HKCU "Software\Sanguine" "Folder"
  ${If} $2 != ""
  ${AndIf} ${FileExists} "$2\Uninstall.exe"
    CopyFiles /SILENT "$2\Uninstall.exe" "$PLUGINSDIR\before.exe"
    ExecWait '"$PLUGINSDIR\before.exe" /S _?=$2'
    Delete "$2\Uninstall.exe"
    RMDir "$2"
  ${EndIf}
SectionEnd

Section "Atrium" Main
  SectionIn RO
  Call CloseApp
  SetOutPath "$INSTDIR"
  File "/oname=Atrium.exe" "${EXE}"
  File "/oname=Autopsy.exe" "${AUTOPSY}"
  File "/oname=Manual.md" "..\MANUAL.md"
  File "/oname=Third-party licences.md" "${LICENCES}"
  CreateShortcut "$SMPROGRAMS\Atrium.lnk" "$INSTDIR\Atrium.exe"
  WriteRegStr HKCU "Software\Atrium" "Folder" "$INSTDIR"
  ; Offered under "Open with" for Markdown files; what opens them now is left alone.
  WriteRegStr HKCU "Software\Classes\Atrium.Markdown" "" "Markdown note"
  WriteRegStr HKCU "Software\Classes\Atrium.Markdown\DefaultIcon" "" "$INSTDIR\Atrium.exe,0"
  WriteRegStr HKCU "Software\Classes\Atrium.Markdown\shell\open\command" "" '"$INSTDIR\Atrium.exe" "%1"'
  WriteRegNone HKCU "Software\Classes\.md\OpenWithProgids" "Atrium.Markdown"
  WriteRegStr HKCU "${GONE}" "DisplayName" "Atrium"
  WriteRegStr HKCU "${GONE}" "DisplayVersion" "${VERSION}"
  WriteRegStr HKCU "${GONE}" "DisplayIcon" "$INSTDIR\Atrium.exe"
  WriteRegStr HKCU "${GONE}" "Publisher" "Atrium"
  WriteRegStr HKCU "${GONE}" "InstallLocation" "$INSTDIR"
  WriteRegStr HKCU "${GONE}" "UninstallString" '"$INSTDIR\Uninstall.exe"'
  WriteRegStr HKCU "${GONE}" "QuietUninstallString" '"$INSTDIR\Uninstall.exe" /S'
  WriteRegDWORD HKCU "${GONE}" "NoModify" 1
  WriteRegDWORD HKCU "${GONE}" "NoRepair" 1
  SectionGetSize ${Main} $0
  WriteRegDWORD HKCU "${GONE}" "EstimatedSize" $0
  WriteUninstaller "$INSTDIR\Uninstall.exe"
SectionEnd

Section "Icon on the desktop" Desk
  ; An update doesn't bring back an icon that was thrown away.
  ${GetParameters} $1
  ClearErrors
  ${GetOptions} $1 "/reopen" $2
  ${IfNot} ${Errors}
  ${AndIfNot} ${FileExists} "$DESKTOP\Atrium.lnk"
    Return
  ${EndIf}
  CreateShortcut "$DESKTOP\Atrium.lnk" "$INSTDIR\Atrium.exe"
SectionEnd

Section /o "Entry in Explorer's menu" Menu
  WriteRegStr HKCU "Software\Classes\Directory\shell\Atrium" "" "Open with Atrium"
  WriteRegStr HKCU "Software\Classes\Directory\shell\Atrium" "Icon" "$INSTDIR\Atrium.exe"
  WriteRegStr HKCU "Software\Classes\Directory\shell\Atrium\command" "" '"$INSTDIR\Atrium.exe" "%1"'
SectionEnd

LangString D1 ${LANG_ENGLISH} "The program itself, with an entry in the Start menu."
LangString D2 ${LANG_ENGLISH} "A shortcut on your desktop."
LangString D3 ${LANG_ENGLISH} "Right-click any folder to open it as a corpus."
!insertmacro MUI_FUNCTION_DESCRIPTION_BEGIN
  !insertmacro MUI_DESCRIPTION_TEXT ${Main} $(D1)
  !insertmacro MUI_DESCRIPTION_TEXT ${Desk} $(D2)
  !insertmacro MUI_DESCRIPTION_TEXT ${Menu} $(D3)
!insertmacro MUI_FUNCTION_DESCRIPTION_END

; Notes, settings and earlier versions are never touched.
Section "Uninstall"
  Call un.CloseApp
  Delete "$INSTDIR\Atrium.exe"
  Delete "$INSTDIR\Autopsy.exe"
  Delete "$INSTDIR\Manual.md"
  Delete "$INSTDIR\Third-party licences.md"
  Delete "$INSTDIR\Uninstall.exe"
  RMDir "$INSTDIR"
  Delete "$SMPROGRAMS\Atrium.lnk"
  Delete "$DESKTOP\Atrium.lnk"
  DeleteRegValue HKCU "Software\Classes\.md\OpenWithProgids" "Atrium.Markdown"
  DeleteRegKey HKCU "Software\Classes\Atrium.Markdown"
  DeleteRegKey HKCU "Software\Classes\Directory\shell\Atrium"
  DeleteRegKey HKCU "${GONE}"
  DeleteRegKey HKCU "Software\Atrium"
SectionEnd
