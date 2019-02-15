<?php

require __DIR__ . '/../database/database_ready_functions.php';

//$data = sqlSelect(null, 'smartloc.kolor_motyw', '*');

$data = "br />
<font size='1'><table class='xdebug-error xe-deprecated' dir='ltr' border='1' cellspacing='0' cellpadding='1'>
<tr><th align='left' bgcolor='#f57900' colspan='5'><span style='background-color: #cc0000; color: #fce94f; font-size: x-large;'>( ! )</span> Deprecated: password_hash(): Use of the 'salt' option to password_hash is deprecated in C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php on line <i>30</i></th></tr>
<tr><th align='left' bgcolor='#e9b96e' colspan='5'>Call Stack</th></tr>
<tr><th align='center' bgcolor='#eeeeec'>#</th><th align='left' bgcolor='#eeeeec'>Time</th><th align='left' bgcolor='#eeeeec'>Memory</th><th align='left' bgcolor='#eeeeec'>Function</th><th align='left' bgcolor='#eeeeec'>Location</th></tr>
<tr><td bgcolor='#eeeeec' align='center'>1</td><td bgcolor='#eeeeec' align='center'>0.2167</td><td bgcolor='#eeeeec' align='right'>382632</td><td bgcolor='#eeeeec'>{main}(  )</td><td title='c:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\phone_http.php' bgcolor='#eeeeec'>...\phone_http.php<b>:</b>0</td></tr>
<tr><td bgcolor='#eeeeec' align='center'>2</td><td bgcolor='#eeeeec' align='center'>0.2168</td><td bgcolor='#eeeeec' align='right'>382632</td><td bgcolor='#eeeeec'>receiveMsgFromPhone(  )</td><td title='c:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\phone_http.php' bgcolor='#eeeeec'>...\phone_http.php<b>:</b>3</td></tr>
<tr><td bgcolor='#eeeeec' align='center'>3</td><td bgcolor='#eeeeec' align='center'>6.4683</td><td bgcolor='#eeeeec' align='right'>622592</td><td bgcolor='#eeeeec'>phonePasswRequest( ???, ??? )</td><td title='c:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\phone_http.php' bgcolor='#eeeeec'>...\phone_http.php<b>:</b>66</td></tr>
<tr><td bgcolor='#eeeeec' align='center'>4</td><td bgcolor='#eeeeec' align='center'>6.5123</td><td bgcolor='#eeeeec' align='right'>623224</td><td bgcolor='#eeeeec'>phonePasswMsg( ??? )</td><td title='C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_request.php' bgcolor='#eeeeec'>...\passw_phone_request.php<b>:</b>30</td></tr>
<tr><td bgcolor='#eeeeec' align='center'>5</td><td bgcolor='#eeeeec' align='center'>6.5220</td><td bgcolor='#eeeeec' align='right'>623648</td><td bgcolor='#eeeeec'><a href='http://www.php.net/function.password-hash' target='_new'>password_hash</a>
( ???, ???, ??? )</td><td title='C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php' bgcolor='#eeeeec'>...\passw_phone_make.php<b>:</b>30</td></tr>
<tr><th align='left' colspan='5' bgcolor='#e9b96e'>Variables in local scope (#4)</th></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$activSmsTime&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec'><pre class='xdebug-var-dump' dir='ltr'>
<small>C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php:30:</small><small>string</small> <font color='#cc0000'>'1550085739'</font> <i>(length=10)</i>
</pre></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$hash&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec' valign='top'><i>Undefined</i></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$lastMsgId&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec' valign='top'><i>Undefined</i></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$maxTime&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec'><pre class='xdebug-var-dump' dir='ltr'>
<small>C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php:30:</small><small>string</small> <font color='#cc0000'>'7200'</font> <i>(length=4)</i>
</pre></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$msg&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec' valign='top'><i>Undefined</i></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$options&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec'><pre class='xdebug-var-dump' dir='ltr'>
<small>C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php:30:</small>
<b>array</b> <i>(size=2)</i>
  'cost' <font color='#888a85'>=&gt;</font> <small>int</small> <font color='#4e9a06'>9</font>
  'salt' <font color='#888a85'>=&gt;</font> <small>string</small> <font color='#cc0000'>'��Yf�{����}k�{��l�r�pO'</font> <i>(length=22)</i>
</pre></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$password&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec'><pre class='xdebug-var-dump' dir='ltr'>
<small>C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php:30:</small><small>string</small> <font color='#cc0000'>'p1&amp;Gef'</font> <i>(length=6)</i>
</pre></td></tr>
<tr><td colspan='2' align='right' bgcolor='#eeeeec' valign='top'><pre>\$phone&nbsp;=</pre></td><td colspan='3' bgcolor='#eeeeec'><pre class='xdebug-var-dump' dir='ltr'>
<small>C:\Programy\004_00_SmartLoc\SmartLoc\src\php\msg_phone\passw_phone_make.php:30:</small><small>string</small> <font color='#cc0000'>'607572007'</font> <i>(length=9)</i>
</pre></td></tr>
</table></font>";
echo sendCleanBuffer($data);
