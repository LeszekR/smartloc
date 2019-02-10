<?php

require __DIR__ . '/../utils/get_http_arg.php';
require __DIR__ . '/colors_make.php';
require __DIR__ . '/../utils/send_http_response.php';


//==============================================================================
$id = getPost('id');
$name = getPost('name');
$data = deleteTheme($id, $name);

if ($data === false) {
    sendHttpResponse(403, 'theme_is_locked');
}
else {
    sendCleanBuffer($data);
}

